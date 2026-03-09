package com.my.streaming.loganalysis;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.my.streaming.common.KafkaProperties;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.connector.kafka.source.reader.deserializer.KafkaRecordDeserializationSchema;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class KafkaLogAnalysisJob {
    public static void main(String[] args) throws Exception {
        Map<String, String> options = parseArgs(args);
        Properties properties = KafkaProperties.load();

        String bootstrap = options.getOrDefault(
                "bootstrap",
                KafkaProperties.get(properties, "kafka.bootstrap.servers", "localhost:29092")
        );
        String topic = options.getOrDefault(
                "topic",
                KafkaProperties.get(properties, "kafka.log-analysis.topic", "log-events")
        );
        String groupId = options.getOrDefault(
                "group",
                KafkaProperties.get(properties, "kafka.log-analysis.group", "log-analysis-local")
        );

        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.setParallelism(1);

        KafkaSource<String> source = KafkaSource.<String>builder()
                .setBootstrapServers(bootstrap)
                .setTopics(topic)
                .setGroupId(groupId)
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setDeserializer(KafkaRecordDeserializationSchema.valueOnly(new SimpleStringSchema()))
                .build();

        DataStream<String> rawLogs = env.fromSource(
                source,
                WatermarkStrategy.noWatermarks(),
                "kafka-log-events-source"
        );

        DataStream<LogEvent> parsedLogs = rawLogs
                .map(new JsonToLogEventMapper())
                .name("deserialize-log-event")
                .filter(event -> event != null)
                .name("filter-invalid-json");

        parsedLogs.print("log-analysis");

        env.execute("Log Analysis Topology");
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> result = new HashMap<>();
        for (String arg : args) {
            if (!arg.startsWith("--") || !arg.contains("=")) {
                continue;
            }
            String[] parts = arg.substring(2).split("=", 2);
            result.put(parts[0], parts[1]);
        }
        return result;
    }

    public static class JsonToLogEventMapper implements org.apache.flink.api.common.functions.MapFunction<String, LogEvent> {
        private transient ObjectMapper objectMapper;

        @Override
        public LogEvent map(String value) throws Exception {
            if (objectMapper == null) {
                objectMapper = new ObjectMapper()
                        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            }

            try {
                return objectMapper.readValue(value, LogEvent.class);
            } catch (Exception e) {
                System.err.println("Skip invalid log record: " + value + " | reason: " + e.getMessage());
                return null;
            }
        }
    }
}

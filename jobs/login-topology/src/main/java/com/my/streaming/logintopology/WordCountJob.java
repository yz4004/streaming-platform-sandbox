package com.my.streaming.logintopology;

import org.apache.flink.api.common.functions.FlatMapFunction;
import org.apache.flink.api.java.tuple.Tuple2;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.util.Collector;

public class WordCountJob {

    public static void main(String[] args) throws Exception {
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        DataStream<String> text = env.fromElements(
                "hello flink flink",
                "hello streaming",
                "flink word count"
        );

        DataStream<Tuple2<String, Integer>> counts =
                text.flatMap(new MyTokenizer())
                        .keyBy(t -> t.f0)
                        .sum(1);
        /*
        * map: 1 input -> 1 output
        * flatMap: 1 input -> 0/n output
        * */

        counts.print();

        env.execute("WordCount (local)");
    }

    // customized FlatMapFunction class.
    // given stream input, process multiple output (string -> split words & count)
    // Tuple2 - flink tuple object
    public static class MyTokenizer implements FlatMapFunction<String, Tuple2<String, Integer>> {
        @Override
        public void flatMap(String value, Collector<Tuple2<String, Integer>> out) {
            for (String w : value.toLowerCase().split("\\W+")) {
                if (!w.isEmpty()) {
                    out.collect(Tuple2.of(w, 1));
                }
            }
        }
    }
}

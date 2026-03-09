package com.my.streaming.loganalysis;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Arrays;

public class LogEvent {
    public String actor;

    @JsonProperty("log_level")
    public String logLevel;

    public String action;
    public String entity;
    public String[] tags;

    @JsonProperty("retry_count")
    public Integer retryCount;

    @JsonProperty("delay_flag")
    public Boolean delayFlag;

    @JsonProperty("error_flag")
    public Boolean errorFlag;

    @JsonProperty("raw_text")
    public String rawText;

    @JsonProperty("event_time")
    public String eventTime;

    public String id;
    public String ts;

    @Override
    public String toString() {
        return "LogEvent{" +
                "actor='" + actor + '\'' +
                ", logLevel='" + logLevel + '\'' +
                ", action='" + action + '\'' +
                ", entity='" + entity + '\'' +
                ", tags=" + Arrays.toString(tags) +
                ", retryCount=" + retryCount +
                ", delayFlag=" + delayFlag +
                ", errorFlag=" + errorFlag +
                ", rawText='" + rawText + '\'' +
                ", eventTime='" + eventTime + '\'' +
                ", id='" + id + '\'' +
                ", ts='" + ts + '\'' +
                '}';
    }
}

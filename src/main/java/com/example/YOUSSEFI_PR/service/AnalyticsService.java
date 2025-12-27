package com.example.YOUSSEFI_PR.service;

import com.example.YOUSSEFI_PR.entities.AnalyticsResult;
import com.example.YOUSSEFI_PR.entities.PageEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.function.Function;

@Configuration
public class AnalyticsService {

    @Bean
    public Function<KStream<String, String>, KStream<String, String>> analyticsFunction(ObjectMapper objectMapper) {
        return input -> {
            Serde<String> stringSerde = Serdes.String();
            KStream<String, String> keyed = input
                    .map((k, v) -> {
                        try {
                            PageEvent ev = objectMapper.readValue(v, PageEvent.class);
                            return KeyValue.pair(ev.getName(), v);
                        } catch (JsonProcessingException e) {
                            return null;
                        }
                    })
                    .filter((k, v) -> k != null && v != null);

            TimeWindows windows = TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(10));

            KTable<Windowed<String>, Long> counts = keyed
                    .groupByKey(Grouped.with(stringSerde, stringSerde))
                    .windowedBy(windows)
                    .count();

            KStream<String, String> resultStream = counts
                    .toStream()
                    .map((windowedKey, count) -> {
                        String type = windowedKey.key();
                        long start = windowedKey.window().start();
                        long end = windowedKey.window().end();
                        AnalyticsResult result = new AnalyticsResult(type, start, end, count);
                        try {
                            return KeyValue.pair(type, objectMapper.writeValueAsString(result));
                        } catch (JsonProcessingException e) {
                            return KeyValue.pair(type, "{\"type\":\"" + type + "\",\"windowStart\":" + start + ",\"windowEnd\":" + end + ",\"count\":" + count + "}");
                        }
                    });

            return resultStream;
        };
    }
}

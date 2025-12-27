package com.example.YOUSSEFI_PR;

import com.example.YOUSSEFI_PR.entities.PageEvent;
import com.example.YOUSSEFI_PR.service.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.test.TestRecord;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsServiceTest {

    @Test
    void countsAreEmittedToOutput() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        AnalyticsService svc = new AnalyticsService();
        var fn = svc.analyticsFunction(mapper);

        StreamsBuilder builder = new StreamsBuilder();
        var input = builder.stream("R2", org.apache.kafka.streams.kstream.Consumed.with(Serdes.String(), Serdes.String()));
        var output = fn.apply(input);
        output.to("analytics");

        Topology topology = builder.build();
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "test-app");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());

        try (TopologyTestDriver driver = new TopologyTestDriver(topology, props)) {
            Serde<String> stringSerde = Serdes.String();
            TestInputTopic<String, String> inputTopic =
                    driver.createInputTopic("R2", stringSerde.serializer(), stringSerde.serializer());
            TestOutputTopic<String, String> outputTopic =
                    driver.createOutputTopic("analytics", stringSerde.deserializer(), stringSerde.deserializer());

            String ev1 = mapper.writeValueAsString(new PageEvent("P1", "U1", new java.util.Date(), 100));
            String ev2 = mapper.writeValueAsString(new PageEvent("P1", "U2", new java.util.Date(), 200));
            inputTopic.pipeInput("k1", ev1);
            inputTopic.pipeInput("k2", ev2);

            TestRecord<String, String> rec = outputTopic.readRecord();
            assertThat(rec).isNotNull();
            assertThat(rec.key()).isEqualTo("P1");
            assertThat(rec.value()).contains("\"count\":");
        }
    }
}

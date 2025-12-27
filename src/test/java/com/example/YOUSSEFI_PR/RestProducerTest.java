package com.example.YOUSSEFI_PR;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RestProducerTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    OutputDestination outputDestination;

    @Test
    void restPublishSendsToTopic() {
        try {
            MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
            mockMvc.perform(get("/publish/R2/PX")).andExpect(status().isOk());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        byte[] payload = outputDestination.receive(2000, "R2").getPayload();
        assertThat(payload).isNotNull();
        String json = new String(payload);
        assertThat(json).contains("\"name\":\"PX\"");
    }
}

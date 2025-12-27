package com.example.YOUSSEFI_PR;

import com.example.YOUSSEFI_PR.service.VisualizationService;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class VisualizationServiceTest {

    @Test
    void registerAndBroadcast() {
        VisualizationService svc = new VisualizationService();
        SseEmitter emitter = svc.register();
        assertThat(emitter).isNotNull();
        assertDoesNotThrow(() -> svc.broadcast("{\"type\":\"P1\",\"count\":1}"));
    }
}


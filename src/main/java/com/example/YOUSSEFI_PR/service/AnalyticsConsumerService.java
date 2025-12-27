package com.example.YOUSSEFI_PR.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class AnalyticsConsumerService {

    private final VisualizationService visualizationService;

    public AnalyticsConsumerService(VisualizationService visualizationService) {
        this.visualizationService = visualizationService;
    }

    @Bean
    public Consumer<String> analyticsConsumer() {
        return visualizationService::broadcast;
    }
}


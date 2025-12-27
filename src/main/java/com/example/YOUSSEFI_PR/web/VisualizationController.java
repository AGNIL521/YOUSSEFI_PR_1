package com.example.YOUSSEFI_PR.web;

import com.example.YOUSSEFI_PR.service.VisualizationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class VisualizationController {

    private final VisualizationService visualizationService;

    public VisualizationController(VisualizationService visualizationService) {
        this.visualizationService = visualizationService;
    }

    @GetMapping("/analytics/sse")
    public SseEmitter streamAnalytics() {
        return visualizationService.register();
    }
}


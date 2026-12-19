package com.scamtruth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "system", "薇薇安｜詐騙手法真相",
            "version", "V4.2.1",
            "time", Instant.now().toString()
        );
    }
}

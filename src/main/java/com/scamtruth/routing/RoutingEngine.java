package com.scamtruth.routing;

import org.springframework.stereotype.Service;

@Service
public class RoutingEngine {
    public String route(String riskLevel) {
        if (riskLevel == null) return "HUMAN_FIRST";
        return switch (riskLevel) {
            case "CRITICAL", "HIGH" -> "HUMAN_FIRST";
            case "MEDIUM" -> "HUMAN_REVIEW";
            case "LOW" -> "AUTO";
            default -> "HUMAN_FIRST";
        };
    }
}

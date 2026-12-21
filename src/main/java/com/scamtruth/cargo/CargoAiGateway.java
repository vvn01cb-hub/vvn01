package com.scamtruth.cargo;

import java.util.List;

/**
 * Boundary for optional Cargo AI intelligence.
 * Cargo output is advisory only and must never become evidence or a verdict by itself.
 */
public interface CargoAiGateway {
    CargoAiAssessment assess(CargoAiRequest request);

    record CargoAiRequest(
        String caseId,
        String normalizedText,
        List<String> claims,
        List<String> unknowns,
        String riskLevel
    ) {}

    record CargoAiAssessment(
        String status,
        List<String> emergingPatterns,
        List<String> adversarialGaps,
        List<String> researchQuestions,
        boolean assistiveOnly,
        boolean independentlyVerified
    ) {}
}

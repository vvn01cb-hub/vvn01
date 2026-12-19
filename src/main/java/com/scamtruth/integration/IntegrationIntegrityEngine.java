package com.scamtruth.integration;

import com.scamtruth.result.AnalysisResult;
import org.springframework.stereotype.Service;

/** Fail-closed integrity checks for the unified terminal/event/trace chain. */
@Service
public class IntegrationIntegrityEngine {
    public void validate(CanonicalInput input) {
        if (input == null) throw new IllegalArgumentException("canonical input 不可為空");
        if (input.caseId().isBlank() || input.eventId().isBlank() || input.traceId().isBlank()) {
            throw new IllegalArgumentException("caseId/eventId/traceId 不可為空");
        }
        if (input.rawText().isBlank()) throw new IllegalArgumentException("rawText 不可為空");
    }

    public void validate(AnalysisResult result, CanonicalInput input) {
        validate(input);
        if (!input.caseId().equals(result.caseId())) throw new IllegalStateException("caseId 鏈結不一致");
        if (!input.rawText().equals(result.originalText())) throw new IllegalStateException("RAW input 不可被覆寫");
        if (!result.cargoAiAssessment().assistiveOnly()) throw new IllegalStateException("AI 必須維持 assistive-only");
        if (result.cargoAiAssessment().independentlyVerified()) {
            throw new IllegalStateException("未經獨立驗證的 AI 不得標記為 independently verified");
        }
    }
}

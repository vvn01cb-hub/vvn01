package com.scamtruth.controller;

import com.scamtruth.casefile.CaseRepository;
import com.scamtruth.input.InputCenter;
import com.scamtruth.integration.IntegrationEvent;
import com.scamtruth.integration.IntegrationLedgerService;
import com.scamtruth.result.AnalysisResult;
import com.scamtruth.security.SensitiveInputMaskingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scam")
public class ScamInputController {
    private final InputCenter inputCenter;
    private final CaseRepository caseRepository;
    private final IntegrationLedgerService integrationLedgerService;
    private final SensitiveInputMaskingService maskingService;

    public ScamInputController(InputCenter inputCenter, CaseRepository caseRepository,
                               IntegrationLedgerService integrationLedgerService,
                               SensitiveInputMaskingService maskingService) {
        this.inputCenter = inputCenter;
        this.caseRepository = caseRepository;
        this.integrationLedgerService = integrationLedgerService;
        this.maskingService = maskingService;
    }

    @PostMapping("/analyze")
    public AnalysisResult analyze(@Valid @RequestBody ScamRequest request) {
        var masked = maskingService.mask(request.text());
        return inputCenter.analyze(request.caseId(), masked.sanitizedText());
    }

    @GetMapping("/{caseId}/events")
    public java.util.List<IntegrationEvent> getEvents(@PathVariable String caseId) {
        return integrationLedgerService.findByCaseId(caseId);
    }

    @GetMapping("/{caseId}")
    public AnalysisResult getCase(@PathVariable String caseId) {
        return caseRepository.findById(caseId)
            .orElseThrow(() -> new CaseNotFoundException(caseId));
    }

    public record ScamRequest(
        @NotBlank(message = "caseId 不可為空") @Size(max = 128, message = "caseId 過長") String caseId,
        @NotBlank(message = "text 不可為空") @Size(max = 10000, message = "text 過長") String text
    ) {}

    public static class CaseNotFoundException extends RuntimeException {
        public CaseNotFoundException(String caseId) { super("找不到案件: " + caseId); }
    }
}

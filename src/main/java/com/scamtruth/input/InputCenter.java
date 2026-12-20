package com.scamtruth.input;

import com.scamtruth.audit.AuditRepository;
import com.scamtruth.casefile.CaseRepository;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.integration.IntegrationIntegrityEngine;
import com.scamtruth.integration.IntegrationLedgerService;
import com.scamtruth.pipeline.JudgmentPipeline;
import com.scamtruth.result.AnalysisResult;
import com.scamtruth.security.SensitiveInputMaskingService;
import com.scamtruth.terminal.TerminalChannel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class InputCenter {
    private final JudgmentPipeline judgmentPipeline;
    private final CaseRepository caseRepository;
    private final AuditRepository auditRepository;
    private final IntegrationIntegrityEngine integrityEngine;
    private final IntegrationLedgerService integrationLedgerService;
    private final SensitiveInputMaskingService maskingService;

    public InputCenter(JudgmentPipeline judgmentPipeline, CaseRepository caseRepository,
                       AuditRepository auditRepository, IntegrationIntegrityEngine integrityEngine,
                       IntegrationLedgerService integrationLedgerService,
                       SensitiveInputMaskingService maskingService) {
        this.judgmentPipeline = judgmentPipeline;
        this.caseRepository = caseRepository;
        this.auditRepository = auditRepository;
        this.integrityEngine = integrityEngine;
        this.integrationLedgerService = integrationLedgerService;
        this.maskingService = maskingService;
    }

    @Transactional
    public AnalysisResult analyze(String text) {
        return analyze(UUID.randomUUID().toString(), text);
    }

    @Transactional
    public AnalysisResult analyze(String caseId, String text) {
        return analyze(CanonicalInput.terminal(TerminalChannel.API, caseId, text));
    }

    @Transactional
    public AnalysisResult analyze(CanonicalInput input) {
        var masked = maskingService.mask(input.rawText());
        var safeInput = new CanonicalInput(input.caseId(), input.eventId(), input.traceId(), input.channel(),
            input.source(), masked.sanitizedText(), input.receivedAt());
        integrityEngine.validate(safeInput);
        integrationLedgerService.inputReceived(safeInput);
        var existing = caseRepository.findById(safeInput.caseId());
        if (existing.isPresent()) {
            integrationLedgerService.analysisReused(safeInput);
            return existing.get();
        }

        var result = judgmentPipeline.analyze(safeInput, List.of());
        integrityEngine.validate(result, safeInput);
        integrationLedgerService.analysisCreated(safeInput, result);
        var saved = caseRepository.save(Objects.requireNonNull(safeInput.caseId()), result);
        auditRepository.record(safeInput.caseId(), "ANALYSIS_CREATED", saved);
        return saved;
    }
}

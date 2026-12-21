package com.scamtruth.input;

import com.scamtruth.audit.AuditRepository;
import com.scamtruth.casefile.CaseRepository;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.integration.IntegrationIntegrityEngine;
import com.scamtruth.integration.IntegrationLedgerService;
import com.scamtruth.pipeline.JudgmentPipeline;
import com.scamtruth.result.AnalysisResult;
import com.scamtruth.terminal.TerminalChannel;
import org.springframework.stereotype.Service;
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

    public InputCenter(JudgmentPipeline judgmentPipeline, CaseRepository caseRepository,
                       AuditRepository auditRepository, IntegrationIntegrityEngine integrityEngine,
                       IntegrationLedgerService integrationLedgerService) {
        this.judgmentPipeline = judgmentPipeline;
        this.caseRepository = caseRepository;
        this.auditRepository = auditRepository;
        this.integrityEngine = integrityEngine;
        this.integrationLedgerService = integrationLedgerService;
    }

    public AnalysisResult analyze(String text) {
        return analyze(UUID.randomUUID().toString(), text);
    }

    public AnalysisResult analyze(String caseId, String text) {
        return analyze(CanonicalInput.terminal(TerminalChannel.API, caseId, text));
    }

    public AnalysisResult analyze(CanonicalInput input) {
        integrityEngine.validate(input);
        integrationLedgerService.inputReceived(input);
        var existing = caseRepository.findById(input.caseId());
        if (existing.isPresent()) {
            integrationLedgerService.analysisReused(input);
            return existing.get();
        }

        var result = judgmentPipeline.analyze(input, List.of());
        integrityEngine.validate(result, input);
        integrationLedgerService.analysisCreated(input, result);
        var saved = caseRepository.save(Objects.requireNonNull(input.caseId()), result);
        auditRepository.record(input.caseId(), "ANALYSIS_CREATED", saved);
        return saved;
    }
}

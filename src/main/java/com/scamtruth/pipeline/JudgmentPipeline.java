package com.scamtruth.pipeline;

import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.cargo.CargoAiGateway;
import com.scamtruth.collector.EvidenceCollector;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.fact.FactExtractionEngine;
import com.scamtruth.evidence.EvidenceMatrix;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.judge.JudgeEngine;
import com.scamtruth.keyword.KeywordEngine;
import com.scamtruth.keyword.KeywordMatch;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.result.AnalysisResult;
import com.scamtruth.result.ResultGenerator;
import com.scamtruth.risk.RiskEngine;
import com.scamtruth.safety.SafetyGateway;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.trace.DecisionTrace;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.verification.VerificationActionEngine;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class JudgmentPipeline {
    private final CoreOptimizationEngine coreOptimizationEngine;
    private final FiveEvidenceEngine fiveEvidenceEngine;
    private final CounterEvidenceEngine counterEvidenceEngine;
    private final ThreeLensEngine threeLensEngine;
    private final ScamDnaEngine scamDnaEngine;
    private final AttackChainEngine attackChainEngine;
    private final MoneyFlowEngine moneyFlowEngine;
    private final ScamTypeEngine scamTypeEngine;
    private final EvidenceCollector evidenceCollector;
    private final ReferenceCheckEngine referenceCheckEngine;
    private final RiskEngine riskEngine;
    private final JudgeEngine judgeEngine;
    private final ResultGenerator resultGenerator;
    private final KeywordEngine keywordEngine;
    private final UnknownEngine unknownEngine;
    private final VerificationActionEngine verificationActionEngine;
    private final SafetyGateway safetyGateway;
    private final CargoAiGateway cargoAiGateway;
    private final FactExtractionEngine factExtractionEngine;

    public JudgmentPipeline(CoreOptimizationEngine coreOptimizationEngine, FiveEvidenceEngine fiveEvidenceEngine, CounterEvidenceEngine counterEvidenceEngine,
                            ThreeLensEngine threeLensEngine, ScamDnaEngine scamDnaEngine,
                            AttackChainEngine attackChainEngine, MoneyFlowEngine moneyFlowEngine,
                            ScamTypeEngine scamTypeEngine, EvidenceCollector evidenceCollector,
                            ReferenceCheckEngine referenceCheckEngine, RiskEngine riskEngine,
                            JudgeEngine judgeEngine, ResultGenerator resultGenerator, KeywordEngine keywordEngine,
                            UnknownEngine unknownEngine, VerificationActionEngine verificationActionEngine,
                            SafetyGateway safetyGateway, CargoAiGateway cargoAiGateway, FactExtractionEngine factExtractionEngine) {
        this.coreOptimizationEngine = coreOptimizationEngine;
        this.fiveEvidenceEngine = fiveEvidenceEngine; this.counterEvidenceEngine = counterEvidenceEngine;
        this.threeLensEngine = threeLensEngine; this.scamDnaEngine = scamDnaEngine;
        this.attackChainEngine = attackChainEngine; this.moneyFlowEngine = moneyFlowEngine;
        this.scamTypeEngine = scamTypeEngine; this.evidenceCollector = evidenceCollector;
        this.referenceCheckEngine = referenceCheckEngine; this.riskEngine = riskEngine;
        this.judgeEngine = judgeEngine; this.resultGenerator = resultGenerator; this.keywordEngine = keywordEngine;
        this.unknownEngine = unknownEngine; this.verificationActionEngine = verificationActionEngine;
        this.safetyGateway = safetyGateway;
        this.cargoAiGateway = cargoAiGateway;
        this.factExtractionEngine = factExtractionEngine;
    }

    public AnalysisResult analyze(String text) { return analyze(UUID.randomUUID().toString(), text); }
    public AnalysisResult analyze(String caseId, String text) { return analyze(caseId, text, keywordEngine.match(text)); }
    public AnalysisResult analyze(String text, List<KeywordMatch> seoKeywords) { return analyze(UUID.randomUUID().toString(), text, seoKeywords); }

    public AnalysisResult analyze(String caseId, String text, List<KeywordMatch> seoKeywords) {
        return analyze(CanonicalInput.terminal(com.scamtruth.terminal.TerminalChannel.API, caseId, text), seoKeywords);
    }

    public AnalysisResult analyze(CanonicalInput input, List<KeywordMatch> seoKeywords) {
        String caseId = input.caseId();
        String text = input.rawText();
        coreOptimizationEngine.preflight(caseId, text);

        // CORE OPTIMIZATION: collect identifiers before judgment; these signals never become SEO metadata.
        var core = coreOptimizationEngine.optimize(caseId, text);
        String analyzedText = core.normalizedText();
        var collected = evidenceCollector.collect(analyzedText);
        var facts = factExtractionEngine.extract(analyzedText);
        var references = referenceCheckEngine.check(collected);
        var five = fiveEvidenceEngine.analyze(analyzedText, core, facts);
        var counter = counterEvidenceEngine.analyze(analyzedText);
        var lens = threeLensEngine.analyze(analyzedText);
        var dna = scamDnaEngine.analyze(analyzedText);
        var chain = attackChainEngine.analyze(dna);
        var money = moneyFlowEngine.analyze(analyzedText);
        var types = scamTypeEngine.classify(analyzedText);
        var unknowns = unknownEngine.analyze(analyzedText, core);

        // Cargo AI is assistive intelligence only. Its output never becomes evidence or a verdict.
        var cargoAiAssessment = cargoAiGateway.assess(new CargoAiGateway.CargoAiRequest(
            caseId, analyzedText, core.extractedClaims(), unknowns.unknowns(), "PENDING"));

        var risk = riskEngine.calculate(lens, dna, chain, money, types, counter, core);
        var matrix = new EvidenceMatrix(five, lens, dna, risk, counter, collected, references, types, chain, money);
        var decision = judgeEngine.judge(matrix, unknowns, counter, core);
        var verification = verificationActionEngine.plan(analyzedText, decision.riskLevel(), core);
        var gateway = safetyGateway.create(decision.riskLevel());

        var supporting = five.fact().stream().filter(e -> e.direction() == com.scamtruth.evidence.EvidenceItem.Direction.SUPPORT)
            .map(com.scamtruth.evidence.EvidenceItem::content).toList();
        var counters = counter.findings();
        var signals = decision.reasonCodes().stream().map(Enum::name).toList();
        var traceChain = new ArrayList<>(chain.stages());
        var trace = new DecisionTrace(signals, supporting, counters, unknowns.unknowns(), unknowns.evidenceCoverageScore(),
            List.copyOf(traceChain), verification.actions());

        return resultGenerator.generate(input, seoKeywords == null ? List.of() : List.copyOf(seoKeywords),
            core, facts, five, lens, dna, decision, unknowns, verification, gateway, trace, counter, collected, references, types, chain, money, cargoAiAssessment);
    }
}

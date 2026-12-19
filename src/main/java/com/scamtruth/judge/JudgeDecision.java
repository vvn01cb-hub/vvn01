package com.scamtruth.judge;

import java.util.List;

public record JudgeDecision(
    int riskScore,
    String riskLevel,
    int confidenceScore,
    String confidenceLevel,
    String routing,
    String decision,
    List<ReasonCode> reasonCodes,
    String conclusion,
    String recommendation
) {}

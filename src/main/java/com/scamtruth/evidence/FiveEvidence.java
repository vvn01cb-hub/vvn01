package com.scamtruth.evidence;

import java.util.List;

public record FiveEvidence(
        List<EvidenceItem> fact,
        List<EvidenceItem> source,
        List<EvidenceItem> logic,
        List<EvidenceItem> psychology,
        List<EvidenceItem> counterEvidence
) {}

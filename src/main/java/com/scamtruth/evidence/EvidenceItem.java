package com.scamtruth.evidence;

public record EvidenceItem(
        String type,
        String content,
        String source,
        int strength,
        Direction direction,
        int confidence,
        String explanation,
        SourceType sourceType,
        EvidenceStatus status,
        boolean independentlyVerified
) {
    public EvidenceItem {
        if (strength < 0 || strength > 100) throw new IllegalArgumentException("strength must be 0..100");
        if (confidence < 0 || confidence > 100) throw new IllegalArgumentException("confidence must be 0..100");
        if (sourceType == null) sourceType = SourceType.UNKNOWN;
        if (status == null) status = EvidenceStatus.UNVERIFIED;
    }

    public EvidenceItem(String type, String content, String source, int strength,
                        Direction direction, int confidence, String explanation) {
        this(type, content, source, strength, direction, confidence, explanation,
                SourceType.UNKNOWN, EvidenceStatus.UNVERIFIED, false);
    }

    public enum Direction { SUPPORT, CONTRADICT }
    public enum SourceType { INPUT, OFFICIAL, INDEPENDENT, UNKNOWN }
    public enum EvidenceStatus { OBSERVED, VERIFIED, UNVERIFIED, CONTRADICTED }
}

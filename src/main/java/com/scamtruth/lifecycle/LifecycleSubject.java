package com.scamtruth.lifecycle;

import java.time.Instant;

public record LifecycleSubject(
        String subjectId,
        String resourceType,
        String resourceId,
        String ownerSystem,
        String classification,
        LifecycleState state,
        String retentionPolicyCode,
        Instant retentionUntil,
        boolean legalHold,
        long version,
        Instant createdAt,
        Instant updatedAt) {
}

package com.scamtruth.audit;

import com.scamtruth.result.AnalysisResult;

public interface AuditRepository {
    void record(String caseId, String eventType, AnalysisResult result);
}

package com.scamtruth.casefile;

import com.scamtruth.result.AnalysisResult;
import java.util.Optional;

public interface CaseRepository {
    Optional<AnalysisResult> findById(String caseId);
    AnalysisResult save(String caseId, AnalysisResult result);
}

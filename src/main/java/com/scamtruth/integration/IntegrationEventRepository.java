package com.scamtruth.integration;

import java.util.List;

public interface IntegrationEventRepository {
    void append(IntegrationEvent event);
    List<IntegrationEvent> findByCaseId(String caseId);
    long countByCaseId(String caseId);
}

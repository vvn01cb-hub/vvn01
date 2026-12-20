package com.scamtruth.audit;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.scamtruth.result.AnalysisResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class JdbcAuditRepository implements AuditRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public JdbcAuditRepository(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    @Override
    public void record(String caseId, String eventType, AnalysisResult result) {
        try {
            // Audit records are metadata-only: never serialize AnalysisResult because it
            // contains case text and potentially sensitive extracted content.
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("status", result.status());
            payload.put("eventId", result.eventId());
            payload.put("traceId", result.traceId());
            payload.put("channel", result.channel());
            payload.put("source", result.source());
            payload.put("receivedAt", result.receivedAt());
            payload.put("analyzedAt", result.analyzedAt());
            payload.put("originalTextPersisted", false);
            payload.put("personalDataIncluded", false);

            jdbc.update("insert into scam_audit(case_id,event_type,system_version,risk_level,routing,event_payload,created_at) values (?,?,?,?,?,?,current_timestamp)",
                caseId, eventType, result.systemVersion(), result.decision().riskLevel(),
                result.decision().routing(), mapper.writeValueAsString(payload));
        } catch (JacksonException e) {
            throw new IllegalStateException("稽核資料無法序列化", e);
        }
    }
}

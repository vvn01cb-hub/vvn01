package com.scamtruth.integration;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcIntegrationEventRepository implements IntegrationEventRepository {
    private final JdbcTemplate jdbc;

    public JdbcIntegrationEventRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void append(IntegrationEvent event) {
        jdbc.update("""
            insert into scam_integration_event
              (event_id, case_id, trace_id, event_type, channel, source, occurred_at, details)
            values (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            event.eventId(), event.caseId(), event.traceId(), event.type().name(),
            event.channel(), event.source(), event.occurredAt(), event.details());
    }

    @Override
    public List<IntegrationEvent> findByCaseId(String caseId) {
        return jdbc.query("""
            select event_id, case_id, trace_id, event_type, channel, source, occurred_at, details
            from scam_integration_event
            where case_id = ?
            order by occurred_at asc, event_id asc
            """, ps -> ps.setString(1, caseId), (rs, rowNum) -> new IntegrationEvent(
                rs.getString("event_id"),
                rs.getString("case_id"),
                rs.getString("trace_id"),
                IntegrationEvent.EventType.valueOf(rs.getString("event_type")),
                rs.getString("channel"),
                rs.getString("source"),
                rs.getTimestamp("occurred_at").toInstant(),
                rs.getString("details")
            ));
    }

    @Override
    public long countByCaseId(String caseId) {
        Long count = jdbc.queryForObject(
            "select count(*) from scam_integration_event where case_id = ?",
            Long.class, caseId);
        return count == null ? 0L : count;
    }
}

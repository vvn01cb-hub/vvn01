package com.scamtruth.casefile;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.scamtruth.result.AnalysisResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Durable case/audit store. H2 is used for MVP; production can replace the JDBC URL with PostgreSQL. */
@Repository
public class JdbcCaseRepository implements CaseRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public JdbcCaseRepository(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    @Override
    public Optional<AnalysisResult> findById(String caseId) {
        var rows = jdbc.query("select payload from scam_cases where case_id = ?", ps -> ps.setString(1, caseId),
            (rs, rowNum) -> rs.getString(1));
        if (rows.isEmpty()) return Optional.empty();
        try {
            return Optional.of(mapper.readValue(rows.get(0), AnalysisResult.class));
        } catch (JacksonException e) {
            throw new IllegalStateException("案件資料無法解析", e);
        }
    }

    @Override
    public AnalysisResult save(String caseId, AnalysisResult result) {
        try {
            String payload = mapper.writeValueAsString(result);
            int updated = jdbc.update("update scam_cases set payload = ?, updated_at = current_timestamp where case_id = ?",
                payload, caseId);
            if (updated == 0) {
                try {
                    jdbc.update("insert into scam_cases(case_id, payload, created_at, updated_at) values (?, ?, current_timestamp, current_timestamp)",
                        caseId, payload);
                } catch (org.springframework.dao.DuplicateKeyException ignored) {
                    // Concurrent request won the insert; return the durable winner below.
                }
            }
            return findById(caseId).orElse(result);
        } catch (JacksonException e) {
            throw new IllegalStateException("案件資料無法儲存", e);
        }
    }
}

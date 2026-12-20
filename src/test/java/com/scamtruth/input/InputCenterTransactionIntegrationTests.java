package com.scamtruth.input;

import com.scamtruth.audit.AuditRepository;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.terminal.TerminalChannel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:input-center-atomicity;DB_CLOSE_DELAY=-1",
    "spring.flyway.enabled=true"
})
@Import(InputCenterTransactionIntegrationTests.FailingAuditConfiguration.class)
class InputCenterTransactionIntegrationTests {
    @Autowired
    private InputCenter inputCenter;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void rollsBackCaseAndIntegrationEventsWhenAuditWriteFails() {
        String caseId = "ATOMIC-ROLLBACK-001";
        CanonicalInput input = CanonicalInput.terminal(
            TerminalChannel.API, caseId, "synthetic transaction rollback test");

        assertThatThrownBy(() -> inputCenter.analyze(input))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("synthetic audit failure");

        Long caseCount = jdbc.queryForObject(
            "select count(*) from scam_cases where case_id = ?", Long.class, caseId);
        Long eventCount = jdbc.queryForObject(
            "select count(*) from scam_integration_event where case_id = ?", Long.class, caseId);

        assertThat(caseCount).isZero();
        assertThat(eventCount).isZero();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FailingAuditConfiguration {
        @Bean
        @Primary
        AuditRepository failingAuditRepository() {
            return (caseId, eventType, result) -> {
                throw new IllegalStateException("synthetic audit failure");
            };
        }
    }
}

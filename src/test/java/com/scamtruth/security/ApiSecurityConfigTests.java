package com.scamtruth.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.security.user.name=security-test",
    "spring.security.user.password=test-only-password"
})
class ApiSecurityConfigTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void apiCaseReadRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/scam/CASE-UNAUTHORIZED"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void terminalEndpointRejectsMissingCredentials() throws Exception {
        mvc.perform(post("/api/terminals/LINE/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"caseId\":\"CASE-UNAUTHORIZED\",\"text\":\"synthetic test\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void terminalEndpointRejectsInvalidCredentials() throws Exception {
        String invalidCredentials = Base64.getEncoder().encodeToString(
            "security-test:wrong-password".getBytes(StandardCharsets.UTF_8));

        mvc.perform(post("/api/terminals/LINE/analyze")
                .header("Authorization", "Basic " + invalidCredentials)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"caseId\":\"CASE-UNAUTHORIZED\",\"text\":\"synthetic test\"}"))
            .andExpect(status().isUnauthorized());
    }
}

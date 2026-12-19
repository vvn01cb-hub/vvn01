package com.scamtruth.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}

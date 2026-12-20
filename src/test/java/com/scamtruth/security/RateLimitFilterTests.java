package com.scamtruth.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import jakarta.servlet.ServletException;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTests {
    @Test
    void firstApiRequestIsAllowedAndNextRequestExceedsLimit() throws ServletException, IOException {
        RateLimitFilter filter = new RateLimitFilter(1);
        FilterChain chain = (request, response) -> {};

        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/api/scam/CASE-1");
        first.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        filter.doFilter(first, firstResponse, chain);
        assertThat(firstResponse.getStatus()).isEqualTo(200);

        MockHttpServletRequest second = new MockHttpServletRequest("GET", "/api/scam/CASE-1");
        second.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(second, secondResponse, chain);
        assertThat(secondResponse.getStatus()).isEqualTo(429);
        assertThat(secondResponse.getHeader("Retry-After")).isEqualTo("60");
    }

    @Test
    void nonApiRequestIsNotRateLimited() throws ServletException, IOException {
        RateLimitFilter filter = new RateLimitFilter(1);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/health");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {});

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void forwardedForHeaderCannotRotateRateLimitIdentity() throws ServletException, IOException {
        RateLimitFilter filter = new RateLimitFilter(1);
        FilterChain chain = (request, response) -> {};

        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/api/scam/CASE-1");
        first.setRemoteAddr("192.0.2.10");
        first.addHeader("X-Forwarded-For", "203.0.113.1");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        filter.doFilter(first, firstResponse, chain);
        assertThat(firstResponse.getStatus()).isEqualTo(200);

        MockHttpServletRequest second = new MockHttpServletRequest("GET", "/api/scam/CASE-1");
        second.setRemoteAddr("192.0.2.10");
        second.addHeader("X-Forwarded-For", "203.0.113.2");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(second, secondResponse, chain);

        assertThat(secondResponse.getStatus()).isEqualTo(429);
    }
}

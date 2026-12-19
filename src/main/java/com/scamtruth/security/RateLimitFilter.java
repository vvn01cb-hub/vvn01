package com.scamtruth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private static final int MAX_CLIENT_KEYS = 10_000;
    private static final String OVERFLOW_KEY = "\u0000overflow";
    private record Window(long epochMinute, AtomicInteger count) {}
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;

    public RateLimitFilter(@Value("${scamtruth.rate-limit-per-minute:60}") int limit) {
        this.limit = Math.max(1, limit);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }
        long minute = Instant.now().getEpochSecond() / 60;
        String key = request.getRemoteAddr();
        Window w;
        synchronized (windows) {
            if (windows.size() >= MAX_CLIENT_KEYS) {
                windows.entrySet().removeIf(entry -> entry.getValue().epochMinute() != minute);
                if (windows.size() >= MAX_CLIENT_KEYS) {
                    key = OVERFLOW_KEY;
                }
            }
            w = windows.compute(key, (k, old) -> old == null || old.epochMinute() != minute
                    ? new Window(minute, new AtomicInteger()) : old);
        }
        int count = w.count().incrementAndGet();
        if (count > limit) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":429,\"message\":\"請稍後再試\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}

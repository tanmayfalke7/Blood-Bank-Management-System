package org.backend.bbms.Utils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate Limiting Filter
 * Phase 10: Security Hardening
 * 
 * Implements token bucket algorithm for rate limiting
 * Prevents API abuse and DoS attacks
 */
@Component
@Slf4j
public class RateLimitingFilter extends OncePerRequestFilter {

    // Rate limit configuration
    private static final int MAX_REQUESTS_PER_MINUTE = 100;
    private static final int AUTH_MAX_REQUESTS_PER_MINUTE = 5;
    private static final long WINDOW_SIZE_MS = 60000; // 1 minute

    // Store request counts per IP address
    private final Map<String, RequestCounter> requestCounts = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();
        
        // Determine rate limit based on endpoint
        int maxRequests = isAuthEndpoint(requestUri) ? 
                AUTH_MAX_REQUESTS_PER_MINUTE : MAX_REQUESTS_PER_MINUTE;
        
        // Check rate limit
        if (!isAllowed(clientIp, maxRequests)) {
            log.warn("Rate limit exceeded for IP: {} on endpoint: {}", clientIp, requestUri);
            response.setStatus(429); // Too Many Requests
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too many requests. Please try again later.\"}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }

    /**
     * Check if request is allowed based on rate limit
     */
    private boolean isAllowed(String clientIp, int maxRequests) {
        long currentTime = System.currentTimeMillis();
        
        RequestCounter counter = requestCounts.computeIfAbsent(clientIp, 
                k -> new RequestCounter(currentTime));
        
        // Reset counter if window has passed
        if (currentTime - counter.windowStart > WINDOW_SIZE_MS) {
            counter.reset(currentTime);
        }
        
        // Check if limit exceeded
        if (counter.count.get() >= maxRequests) {
            return false;
        }
        
        // Increment counter
        counter.count.incrementAndGet();
        return true;
    }

    /**
     * Check if endpoint is authentication-related
     */
    private boolean isAuthEndpoint(String uri) {
        return uri.contains("/api/auth/");
    }

    /**
     * Get client IP address from request
     * Handles proxy headers
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_CLUSTER_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_FORWARDED");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_VIA");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // Handle multiple IPs (take first one)
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }

    /**
     * Request counter for rate limiting
     */
    private static class RequestCounter {
        private final AtomicInteger count;
        private long windowStart;

        public RequestCounter(long windowStart) {
            this.count = new AtomicInteger(0);
            this.windowStart = windowStart;
        }

        public void reset(long newWindowStart) {
            this.count.set(0);
            this.windowStart = newWindowStart;
        }
    }

    /**
     * Cleanup old entries periodically
     * This should be called by a scheduled task
     */
    public void cleanup() {
        long currentTime = System.currentTimeMillis();
        requestCounts.entrySet().removeIf(entry -> 
                currentTime - entry.getValue().windowStart > WINDOW_SIZE_MS * 2);
    }
}

package com.rubdev476.next_ride.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

public class GlobalRateLimitFilter extends OncePerRequestFilter {

    private final Cache<String, Bucket> buckets;
    private final long capacity;
    private final long refillTokens;
    private final long refillMinutes;
    private final ErrorResponseWriter errorResponseWriter;

    public GlobalRateLimitFilter(
            ErrorResponseWriter errorResponseWriter,
            @Value("${api.rate-limit.capacity:30}") long capacity,
            @Value("${api.rate-limit.refill-tokens:10}") long refillTokens,
            @Value("${api.rate-limit.refill-minutes:1}") long refillMinutes
    ) {
        this.errorResponseWriter = errorResponseWriter;
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillMinutes = refillMinutes;
        this.buckets = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterAccess(Duration.ofMinutes(15))
                .build();
    }

    private Bucket createNewBucket() {
        return Bucket.builder()
                .addLimit(limit -> limit
                        .capacity(capacity)
                        .refillGreedy(refillTokens, Duration.ofMinutes(refillMinutes)))
                .build();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = resolveClientIp(request);
        Bucket bucket = buckets.get(clientIp, key -> createNewBucket());

        if (bucket != null && bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }

        errorResponseWriter.write(
                response,
                "Rate limit exceeded",
                request.getRequestURI(),
                HttpStatus.TOO_MANY_REQUESTS.value()
        );
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

package com.rubdev476.next_ride.security;

import com.rubdev476.next_ride.common.util.ErrorResponseWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public class ApiKeyFilter extends OncePerRequestFilter {

    private final byte[] expectedApiKeyBytes;
    private final ErrorResponseWriter errorResponseWriter;

    public ApiKeyFilter(String apiKey, ErrorResponseWriter errorResponseWriter) {
        this.expectedApiKeyBytes = apiKey.getBytes(StandardCharsets.UTF_8);
        this.errorResponseWriter = errorResponseWriter;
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

        String header = request.getHeader("x-api-key");
        if (header == null || !isValidApiKey(header)) {
            errorResponseWriter.write(
                    response,
                    "Invalid API Key",
                    request.getRequestURI(),
                    HttpStatus.UNAUTHORIZED.value()
            );
            return;
        }

        var authentication = new UsernamePasswordAuthenticationToken(
                "api-client",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_API_CLIENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private boolean isValidApiKey(String provided) {
        return MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                expectedApiKeyBytes
        );
    }
}

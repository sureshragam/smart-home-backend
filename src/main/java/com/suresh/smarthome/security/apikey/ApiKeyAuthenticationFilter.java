package com.suresh.smarthome.security.apikey;

import java.io.IOException;

import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyProperties apiKeyProperties;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return !request.getServletPath().startsWith("/api/integration/");
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey == null || apiKey.isBlank()) {

            log.warn("Rejected integration request with missing API key: {}",
                    request.getRequestURI());
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Missing API Key");

            return;
        }

        if (!apiKey.equals(apiKeyProperties.getApiKey())) {

            log.warn("Rejected integration request with invalid API key: {}",
                    request.getRequestURI());
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid API Key");

            return;
        }

        ApiKeyAuthenticationToken authentication =
                new ApiKeyAuthenticationToken(apiKey);

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
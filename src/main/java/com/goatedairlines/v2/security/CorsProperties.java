package com.goatedairlines.v2.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Binds {@code app.cors.allowed-origins} (a comma-separated env var,
 * relaxed-bound by Spring Boot into a List) so the allowed frontend
 * origins are configured, not hardcoded.
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(

        List<String> allowedOrigins

) {
}

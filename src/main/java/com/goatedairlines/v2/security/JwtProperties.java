package com.goatedairlines.v2.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the {@code app.jwt.*} keys from application.yml.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(

        String secret,
        long expirationMs,
        String issuer

) {
}

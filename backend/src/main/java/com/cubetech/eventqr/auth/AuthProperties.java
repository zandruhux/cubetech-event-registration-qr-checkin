package com.cubetech.eventqr.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * app.auth.* in application.yml.
 * jwtSecret: the key that signs sign-in tokens (at least 32 characters). Leave it empty and a random key is
 * made at startup, which still works but signs everyone out whenever the server restarts.
 */
@ConfigurationProperties("app.auth")
public record AuthProperties(String jwtSecret, int tokenHours) {
}

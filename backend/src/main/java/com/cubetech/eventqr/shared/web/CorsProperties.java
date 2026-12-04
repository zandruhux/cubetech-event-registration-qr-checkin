package com.cubetech.eventqr.shared.web;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Frontend origins allowed to call the API (from CORS_ALLOWED_ORIGINS).
 */
@ConfigurationProperties("app.cors")
public record CorsProperties(List<String> allowedOrigins) {
}

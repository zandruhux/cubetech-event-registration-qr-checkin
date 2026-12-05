package com.cubetech.eventqr.shared.web;

import java.time.Clock;
import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Rate limits for the endpoints where someone could keep guessing.
 * Each endpoint has its own counter per client address. Sign-in has its own, check-in gets one when it is built.
 */
@Configuration
@EnableConfigurationProperties(RateLimitProperties.class)
public class RateLimitConfig implements WebMvcConfigurer {

    private final RateLimitProperties properties;
    private final Clock clock;

    public RateLimitConfig(RateLimitProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(limit(properties.lookupPerMinute()))
                .addPathPatterns("/api/tickets/lookup");
        registry.addInterceptor(limit(properties.loginPerMinute()))
                .addPathPatterns("/api/auth/login");
    }

    private RateLimitInterceptor limit(int perMinute) {
        return new RateLimitInterceptor(new RateLimiter(clock, perMinute, Duration.ofMinutes(1)));
    }
}

package com.cubetech.eventqr.shared.web;

import java.time.Clock;
import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Rate limits for the endpoints where someone could keep guessing.
 * Each endpoint has its own counter per client address. Sign-in and check-in have their own.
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
        // Generous: a whole door team may share one venue wifi address, so they share one counter.
        registry.addInterceptor(limit(properties.checkInPerMinute()))
                .addPathPatterns("/api/staff/events/*/check-ins");
    }

    private RateLimitInterceptor limit(int perMinute) {
        return new RateLimitInterceptor(new RateLimiter(clock, perMinute, Duration.ofMinutes(1)));
    }
}

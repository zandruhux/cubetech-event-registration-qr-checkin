package com.cubetech.eventqr.shared.time;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * All event times follow Cebu local time (Asia/Manila, UTC+8).
 * Code asks the injected Clock for "now", so tests can fix the date.
 */
@Configuration
public class TimeConfig {

    public static final ZoneId CEBU = ZoneId.of("Asia/Manila");

    @Bean
    public Clock clock() {
        return Clock.system(CEBU);
    }
}

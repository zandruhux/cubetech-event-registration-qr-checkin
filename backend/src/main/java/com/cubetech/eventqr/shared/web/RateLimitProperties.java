package com.cubetech.eventqr.shared.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** How many requests one client address may make per minute (app.rate-limit.* in application.yml). */
@ConfigurationProperties("app.rate-limit")
public record RateLimitProperties(int lookupPerMinute, int loginPerMinute, int checkInPerMinute) {
}

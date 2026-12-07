package com.cubetech.eventqr.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/**
 * Full app + MockMvc + test database. Demo data is off, so each test sets up exactly the rows it needs.
 * Rate limits are set very high so tests that make many requests aren't turned away.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = {"app.demo-data.enabled=false", "app.rate-limit.lookup-per-minute=1000",
        "app.rate-limit.login-per-minute=1000",
        "app.rate-limit.check-in-per-minute=1000"})
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
public @interface IntegrationTest {
}

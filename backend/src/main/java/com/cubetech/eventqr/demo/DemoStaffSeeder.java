package com.cubetech.eventqr.demo;

import com.cubetech.eventqr.auth.StaffRepository;
import com.cubetech.eventqr.auth.StaffRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the demo staff account the reviewers sign in with (the login is written in the README).
 * Only the bcrypt hash of the password is saved. Runs on every start but never changes an existing account.
 * Turn it off together with the demo events using DEMO_DATA_ENABLED=false.
 */
@Component
public class DemoStaffSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoStaffSeeder.class);

    private final StaffRepository staff;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String username;
    private final String password;

    public DemoStaffSeeder(
            StaffRepository staff,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo-data.enabled}") boolean enabled,
            @Value("${app.demo-staff.username}") String username,
            @Value("${app.demo-staff.password}") String password) {
        this.staff = staff;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled || staff.findByUsername(username).isPresent()) {
            return;
        }
        staff.insert(username, passwordEncoder.encode(password), "Demo Staff", StaffRole.STAFF);
        log.info("Created the demo staff account '{}'", username);
    }
}

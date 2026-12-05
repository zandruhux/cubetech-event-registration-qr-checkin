package com.cubetech.eventqr.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Signs the token a staff member gets after signing in. It holds the username, name and role, and expires. */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration lifetime;

    public TokenService(JwtEncoder encoder, Clock clock, AuthProperties properties) {
        this.encoder = encoder;
        this.clock = clock;
        this.lifetime = Duration.ofHours(properties.tokenHours());
    }

    public IssuedToken issue(StaffUser staff) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(lifetime);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(staff.username())
                .claim("name", staff.fullName())
                .claim("role", staff.role().name())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new IssuedToken(token, expiresAt);
    }

    public record IssuedToken(String value, Instant expiresAt) {
    }
}

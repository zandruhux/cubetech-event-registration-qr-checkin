package com.cubetech.eventqr.auth;

import com.cubetech.eventqr.shared.error.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Sign-in rules. A wrong username and a wrong password give the same answer, so nobody can find out
 * which usernames exist. An unknown username still gets a password check against a dummy hash,
 * so it also takes the same time.
 */
@Service
public class AuthService {

    private static final String FAILED = "Incorrect username or password.";

    private final StaffRepository staff;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final String dummyHash;

    public AuthService(StaffRepository staff, PasswordEncoder passwordEncoder, TokenService tokens) {
        this.staff = staff;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    public LoginResponse login(LoginRequest request) {
        StaffUser user = staff.findByUsername(request.username()).orElse(null);

        boolean passwordMatches = passwordEncoder.matches(
                request.password(), user == null ? dummyHash : user.passwordHash());
        if (user == null || !passwordMatches) {
            throw ApiException.unauthorized(FAILED);
        }

        TokenService.IssuedToken token = tokens.issue(user);
        return new LoginResponse(token.value(), token.expiresAt(), user.username(), user.fullName(), user.role());
    }
}

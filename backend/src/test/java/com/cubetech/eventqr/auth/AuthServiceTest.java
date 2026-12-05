package com.cubetech.eventqr.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.cubetech.eventqr.shared.error.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** The sign-in rules, tested without a database. */
class AuthServiceTest {

    PasswordEncoder encoder = new BCryptPasswordEncoder();
    StaffRepository repository = mock(StaffRepository.class);
    TokenService tokens = mock(TokenService.class);
    AuthService service = new AuthService(repository, encoder, tokens);

    StaffUser maria = new StaffUser(7, "maria", encoder.encode("Right-Pass-1"), "Maria Santos", StaffRole.STAFF);

    @Test
    void rightPasswordIssuesAToken() {
        when(repository.findByUsername("maria")).thenReturn(Optional.of(maria));
        when(tokens.issue(maria)).thenReturn(new TokenService.IssuedToken("signed-token", Instant.parse("2026-12-10T10:00:00Z")));

        LoginResponse response = service.login(new LoginRequest("maria", "Right-Pass-1"));

        assertThat(response.token()).isEqualTo("signed-token");
        assertThat(response.fullName()).isEqualTo("Maria Santos");
    }

    @Test
    void wrongPasswordAndUnknownUserAreRefusedWithTheSameMessageAndNoToken() {
        when(repository.findByUsername("maria")).thenReturn(Optional.of(maria));
        when(repository.findByUsername("ghost")).thenReturn(Optional.empty());

        for (LoginRequest request : new LoginRequest[] {
                new LoginRequest("maria", "Wrong-Pass-1"), new LoginRequest("ghost", "Right-Pass-1")}) {
            assertThatThrownBy(() -> service.login(request))
                    .isInstanceOf(ApiException.class)
                    .hasMessage("Incorrect username or password.")
                    .extracting(e -> ((ApiException) e).getStatus())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);
        }
        verify(tokens, never()).issue(any());
    }
}

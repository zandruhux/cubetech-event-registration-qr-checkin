package com.cubetech.eventqr.demo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.cubetech.eventqr.auth.StaffRepository;
import com.cubetech.eventqr.auth.StaffRole;
import com.cubetech.eventqr.auth.StaffUser;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class DemoStaffSeederTest {

    StaffRepository repository = mock(StaffRepository.class);
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void createsTheDemoAccountWithAHashedPassword() {
        when(repository.findByUsername("staff")).thenReturn(Optional.empty());

        new DemoStaffSeeder(repository, encoder, true, "staff", "Demo-Pass-1").run(null);

        org.mockito.ArgumentCaptor<String> hash = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(repository).insert(eq("staff"), hash.capture(), eq("Demo Staff"), eq(StaffRole.STAFF));
        org.junit.jupiter.api.Assertions.assertTrue(encoder.matches("Demo-Pass-1", hash.getValue()));
        org.junit.jupiter.api.Assertions.assertNotEquals("Demo-Pass-1", hash.getValue());
    }

    @Test
    void leavesAnExistingAccountAlone() {
        when(repository.findByUsername("staff"))
                .thenReturn(Optional.of(new StaffUser(1, "staff", "hash", "Someone", StaffRole.ADMIN)));

        new DemoStaffSeeder(repository, encoder, true, "staff", "Demo-Pass-1").run(null);

        verify(repository, never()).insert(any(), any(), any(), any());
    }

    @Test
    void doesNothingWhenDemoDataIsOff() {
        new DemoStaffSeeder(repository, encoder, false, "staff", "Demo-Pass-1").run(null);

        verify(repository, never()).insert(any(), any(), any(), any());
    }
}

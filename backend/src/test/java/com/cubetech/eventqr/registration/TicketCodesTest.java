package com.cubetech.eventqr.registration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TicketCodesTest {

    @Test
    void codesHaveTheExpectedReadableFormat() {
        String code = TicketCodes.generate();

        assertThat(code).matches("TKT-[2-9A-HJKMNP-TV-Z]{4}-[2-9A-HJKMNP-TV-Z]{4}-[2-9A-HJKMNP-TV-Z]{4}");
    }

    @Test
    void codesDoNotRepeat() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            codes.add(TicketCodes.generate());
        }

        assertThat(codes).hasSize(10_000);
    }
}

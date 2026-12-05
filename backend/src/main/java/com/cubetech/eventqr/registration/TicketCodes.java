package com.cubetech.eventqr.registration;

import java.security.SecureRandom;

/**
 * Creates ticket codes like TKT-7K3P-9QXM-4TAB.
 * 12 random characters from a 30-letter alphabet (about 59 bits), so codes cannot be guessed
 * or counted up like TKT-0001. Look-alike characters (0/O, 1/I/L, U) are left out so codes
 * are easy to read out and type at the door.
 */
public final class TicketCodes {

    private static final String ALPHABET = "23456789ABCDEFGHJKMNPQRSTVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TicketCodes() {
    }

    public static String generate() {
        StringBuilder code = new StringBuilder("TKT");
        for (int i = 0; i < 12; i++) {
            if (i % 4 == 0) {
                code.append('-');
            }
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}

package com.meetingassistant.identity.adapter.out.security;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;

@Component
public class VerificationCodeGenerator {

    private static final int CODE_RANGE = 1_000_000;

    private final SecureRandom secureRandom;

    public VerificationCodeGenerator(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    public String generate() {
        return String.format(Locale.ROOT, "%06d", secureRandom.nextInt(CODE_RANGE));
    }
}

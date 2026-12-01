package com.meetingassistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Base64;

@ConfigurationProperties(prefix = "security.email-verification")
public record EmailVerificationProperties(String codePepper, String from) {

    public EmailVerificationProperties {
        if (codePepper == null || from == null || from.isBlank()) {
            throw new IllegalArgumentException("Verification email configuration is required");
        }
        byte[] key;
        try {
            key = Base64.getDecoder().decode(codePepper);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("VERIFICATION_CODE_PEPPER must be Base64 encoded", exception);
        }
        if (key.length < 32) {
            throw new IllegalArgumentException("VERIFICATION_CODE_PEPPER must contain at least 32 bytes");
        }
    }

    public byte[] decodedPepper() {
        return Base64.getDecoder().decode(codePepper);
    }
}

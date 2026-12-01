package com.meetingassistant.identity.application.port.out;

import java.util.UUID;

public interface VerificationCodeHasher {

    String hash(UUID userId, String code);

    boolean matches(UUID userId, String code, String expectedHash);
}

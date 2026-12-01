package com.meetingassistant.identity.domain;

import java.time.Instant;
import java.util.UUID;

public record AccountUser(
        UUID id,
        String email,
        String passwordHash,
        AccountRole role,
        boolean enabled,
        Instant createdAt,
        boolean emailVerified,
        Instant emailVerifiedAt) {

    public AccountUser verifyEmail(Instant verifiedAt) {
        return new AccountUser(id, email, passwordHash, role, enabled, createdAt, true, verifiedAt);
    }
}

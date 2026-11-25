package com.meetingassistant.identity.domain;

import java.time.Instant;
import java.util.UUID;

public record RefreshSession(
        UUID id,
        UUID userId,
        String tokenHash,
        UUID familyId,
        Instant createdAt,
        Instant expiresAt,
        Instant revokedAt) {

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpiredAt(Instant instant) {
        return !expiresAt.isAfter(instant);
    }

    public RefreshSession revoke(Instant instant) {
        return new RefreshSession(id, userId, tokenHash, familyId, createdAt, expiresAt, instant);
    }
}

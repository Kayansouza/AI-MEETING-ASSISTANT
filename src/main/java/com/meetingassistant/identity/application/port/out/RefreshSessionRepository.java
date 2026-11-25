package com.meetingassistant.identity.application.port.out;

import com.meetingassistant.identity.domain.RefreshSession;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshSessionRepository {

    RefreshSession save(RefreshSession session);

    Optional<RefreshSession> findByTokenHashForUpdate(String tokenHash);

    void revokeFamily(UUID familyId, Instant revokedAt);

    void revokeByTokenHash(String tokenHash, Instant revokedAt);
}

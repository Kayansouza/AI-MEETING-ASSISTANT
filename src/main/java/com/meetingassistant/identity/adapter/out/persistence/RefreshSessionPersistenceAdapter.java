package com.meetingassistant.identity.adapter.out.persistence;

import com.meetingassistant.identity.adapter.out.persistence.entity.RefreshSessionEntity;
import com.meetingassistant.identity.adapter.out.persistence.repository.JpaRefreshSessionRepository;
import com.meetingassistant.identity.adapter.out.persistence.repository.JpaUserRepository;
import com.meetingassistant.identity.application.port.out.RefreshSessionRepository;
import com.meetingassistant.identity.domain.RefreshSession;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshSessionPersistenceAdapter implements RefreshSessionRepository {

    private final JpaRefreshSessionRepository sessions;
    private final JpaUserRepository users;

    public RefreshSessionPersistenceAdapter(JpaRefreshSessionRepository sessions, JpaUserRepository users) {
        this.sessions = sessions;
        this.users = users;
    }

    @Override
    public RefreshSession save(RefreshSession session) {
        RefreshSessionEntity entity = new RefreshSessionEntity(
                session.id(),
                users.getReferenceById(session.userId()),
                session.tokenHash(),
                session.familyId(),
                session.createdAt(),
                session.expiresAt(),
                session.revokedAt());
        return toDomain(sessions.saveAndFlush(entity));
    }

    @Override
    public Optional<RefreshSession> findByTokenHashForUpdate(String tokenHash) {
        return sessions.findByTokenHashForUpdate(tokenHash).map(RefreshSessionPersistenceAdapter::toDomain);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant revokedAt) {
        sessions.revokeFamily(familyId, revokedAt);
    }

    @Override
    public void revokeByTokenHash(String tokenHash, Instant revokedAt) {
        sessions.revokeByTokenHash(tokenHash, revokedAt);
    }

    private static RefreshSession toDomain(RefreshSessionEntity entity) {
        return new RefreshSession(entity.getId(), entity.getUser().getId(), entity.getTokenHash(),
                entity.getFamilyId(), entity.getCreatedAt(), entity.getExpiresAt(), entity.getRevokedAt());
    }
}

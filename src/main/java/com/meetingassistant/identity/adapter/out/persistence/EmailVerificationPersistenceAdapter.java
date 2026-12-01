package com.meetingassistant.identity.adapter.out.persistence;

import com.meetingassistant.identity.adapter.out.persistence.entity.EmailVerificationChallengeEntity;
import com.meetingassistant.identity.adapter.out.persistence.repository.JpaEmailVerificationChallengeRepository;
import com.meetingassistant.identity.adapter.out.persistence.repository.JpaUserRepository;
import com.meetingassistant.identity.application.port.out.EmailVerificationChallengeRepository;
import com.meetingassistant.identity.domain.EmailVerificationChallenge;
import com.meetingassistant.identity.domain.VerificationChallengeStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EmailVerificationPersistenceAdapter implements EmailVerificationChallengeRepository {

    private static final List<VerificationChallengeStatus> ACTIVE_STATUSES = List.of(
            VerificationChallengeStatus.PENDING_DELIVERY,
            VerificationChallengeStatus.SENT);

    private final JpaEmailVerificationChallengeRepository challenges;
    private final JpaUserRepository users;

    public EmailVerificationPersistenceAdapter(
            JpaEmailVerificationChallengeRepository challenges,
            JpaUserRepository users) {
        this.challenges = challenges;
        this.users = users;
    }

    @Override
    public EmailVerificationChallenge save(EmailVerificationChallenge challenge) {
        EmailVerificationChallengeEntity entity = new EmailVerificationChallengeEntity(
                challenge.id(),
                users.getReferenceById(challenge.userId()),
                challenge.codeHash(),
                challenge.createdAt(),
                challenge.expiresAt(),
                challenge.failedAttempts(),
                challenge.status(),
                challenge.sentAt(),
                challenge.consumedAt(),
                challenge.invalidatedAt());
        return toDomain(challenges.saveAndFlush(entity));
    }

    @Override
    public Optional<EmailVerificationChallenge> findByIdForUpdate(UUID id) {
        return challenges.findByIdForUpdate(id).map(EmailVerificationPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<EmailVerificationChallenge> findActiveForUpdate(UUID userId) {
        return challenges.findFirstByUser_IdAndStatusInOrderByCreatedAtDesc(userId, ACTIVE_STATUSES)
                .map(EmailVerificationPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<EmailVerificationChallenge> findLatestForUpdate(UUID userId) {
        return challenges.findFirstByUser_IdOrderByCreatedAtDesc(userId)
                .map(EmailVerificationPersistenceAdapter::toDomain);
    }

    @Override
    public long countCreatedSince(UUID userId, Instant since) {
        return challenges.countByUser_IdAndCreatedAtGreaterThanEqual(userId, since);
    }

    private static EmailVerificationChallenge toDomain(EmailVerificationChallengeEntity entity) {
        return new EmailVerificationChallenge(
                entity.getId(),
                entity.getUser().getId(),
                entity.getCodeHash(),
                entity.getCreatedAt(),
                entity.getExpiresAt(),
                entity.getFailedAttempts(),
                entity.getStatus(),
                entity.getSentAt(),
                entity.getConsumedAt(),
                entity.getInvalidatedAt());
    }
}

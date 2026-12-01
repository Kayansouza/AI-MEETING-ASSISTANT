package com.meetingassistant.identity.adapter.out.persistence.repository;

import com.meetingassistant.identity.adapter.out.persistence.entity.EmailVerificationChallengeEntity;
import com.meetingassistant.identity.domain.VerificationChallengeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface JpaEmailVerificationChallengeRepository
        extends JpaRepository<EmailVerificationChallengeEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationChallengeEntity> findFirstByUser_IdAndStatusInOrderByCreatedAtDesc(
            UUID userId, Collection<VerificationChallengeStatus> activeStatuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationChallengeEntity> findFirstByUser_IdOrderByCreatedAtDesc(UUID userId);

    long countByUser_IdAndCreatedAtGreaterThanEqual(UUID userId, Instant since);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from EmailVerificationChallengeEntity c where c.id = :id")
    Optional<EmailVerificationChallengeEntity> findByIdForUpdate(@Param("id") UUID id);
}

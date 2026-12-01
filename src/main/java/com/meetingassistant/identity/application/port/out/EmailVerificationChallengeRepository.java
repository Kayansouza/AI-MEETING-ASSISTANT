package com.meetingassistant.identity.application.port.out;

import com.meetingassistant.identity.domain.EmailVerificationChallenge;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationChallengeRepository {

    EmailVerificationChallenge save(EmailVerificationChallenge challenge);

    Optional<EmailVerificationChallenge> findByIdForUpdate(UUID id);

    Optional<EmailVerificationChallenge> findActiveForUpdate(UUID userId);

    Optional<EmailVerificationChallenge> findLatestForUpdate(UUID userId);

    long countCreatedSince(UUID userId, Instant since);
}

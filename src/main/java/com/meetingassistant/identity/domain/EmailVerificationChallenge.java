package com.meetingassistant.identity.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record EmailVerificationChallenge(
        UUID id,
        UUID userId,
        String codeHash,
        Instant createdAt,
        Instant expiresAt,
        int failedAttempts,
        VerificationChallengeStatus status,
        Instant sentAt,
        Instant consumedAt,
        Instant invalidatedAt) {

    public boolean isActive() {
        return status == VerificationChallengeStatus.PENDING_DELIVERY
                || status == VerificationChallengeStatus.SENT;
    }

    public boolean isExpiredAt(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public EmailVerificationChallenge markSent(Instant now, Duration validity) {
        return new EmailVerificationChallenge(id, userId, codeHash, createdAt, now.plus(validity), failedAttempts,
                VerificationChallengeStatus.SENT, now, consumedAt, invalidatedAt);
    }

    public EmailVerificationChallenge markDeliveryFailed(Instant now) {
        return new EmailVerificationChallenge(id, userId, codeHash, createdAt, expiresAt, failedAttempts,
                VerificationChallengeStatus.DELIVERY_FAILED, sentAt, consumedAt, now);
    }

    public EmailVerificationChallenge consume(Instant now) {
        return new EmailVerificationChallenge(id, userId, codeHash, createdAt, expiresAt, failedAttempts,
                VerificationChallengeStatus.CONSUMED, sentAt, now, invalidatedAt);
    }

    public EmailVerificationChallenge invalidate(Instant now) {
        return new EmailVerificationChallenge(id, userId, codeHash, createdAt, expiresAt, failedAttempts,
                VerificationChallengeStatus.INVALIDATED, sentAt, consumedAt, now);
    }

    public EmailVerificationChallenge recordFailedAttempt(Instant now, int maximumAttempts) {
        int attempts = failedAttempts + 1;
        if (attempts >= maximumAttempts) {
            return new EmailVerificationChallenge(id, userId, codeHash, createdAt, expiresAt, attempts,
                    VerificationChallengeStatus.INVALIDATED, sentAt, consumedAt, now);
        }
        return new EmailVerificationChallenge(id, userId, codeHash, createdAt, expiresAt, attempts,
                status, sentAt, consumedAt, invalidatedAt);
    }
}

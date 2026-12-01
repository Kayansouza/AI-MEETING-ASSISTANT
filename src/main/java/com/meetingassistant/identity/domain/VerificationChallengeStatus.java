package com.meetingassistant.identity.domain;

public enum VerificationChallengeStatus {
    PENDING_DELIVERY,
    SENT,
    DELIVERY_FAILED,
    CONSUMED,
    INVALIDATED
}

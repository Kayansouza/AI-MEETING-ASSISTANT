ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN email_verified_at TIMESTAMP WITH TIME ZONE,
    ADD CONSTRAINT chk_users_email_verification_state
        CHECK ((email_verified AND email_verified_at IS NOT NULL)
            OR (NOT email_verified AND email_verified_at IS NULL));

UPDATE users
SET email_verified = FALSE,
    email_verified_at = NULL;

UPDATE refresh_sessions
SET revoked_at = COALESCE(revoked_at, CURRENT_TIMESTAMP);

CREATE TABLE email_verification_challenges (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    failed_attempts INTEGER NOT NULL DEFAULT 0 CHECK (failed_attempts >= 0),
    status VARCHAR(24) NOT NULL CHECK (status IN (
        'PENDING_DELIVERY',
        'SENT',
        'DELIVERY_FAILED',
        'CONSUMED',
        'INVALIDATED'
    )),
    sent_at TIMESTAMP WITH TIME ZONE,
    consumed_at TIMESTAMP WITH TIME ZONE,
    invalidated_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_email_verification_challenge_expiry CHECK (expires_at > created_at)
);

CREATE INDEX idx_email_verification_challenges_user_created
    ON email_verification_challenges(user_id, created_at DESC);
CREATE INDEX idx_email_verification_challenges_user_status
    ON email_verification_challenges(user_id, status);

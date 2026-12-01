package com.meetingassistant.identity.application;

public class VerificationFailedException extends RuntimeException {

    public VerificationFailedException() {
        super("Verification could not be completed");
    }
}

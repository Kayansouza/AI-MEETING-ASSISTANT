package com.meetingassistant.identity.application;

public class InvalidCorporateEmailException extends RuntimeException {

    public InvalidCorporateEmailException() {
        super("Only email addresses with the exact corporate domain telefonica.com are allowed");
    }
}

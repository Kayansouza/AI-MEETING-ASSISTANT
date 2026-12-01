package com.meetingassistant.identity.application.port.out;

public interface VerificationEmailSender {

    void sendVerificationCode(String email, String code);
}

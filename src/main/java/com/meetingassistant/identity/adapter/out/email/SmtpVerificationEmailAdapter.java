package com.meetingassistant.identity.adapter.out.email;

import com.meetingassistant.config.EmailVerificationProperties;
import com.meetingassistant.identity.application.port.out.VerificationEmailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class SmtpVerificationEmailAdapter implements VerificationEmailSender {

    private final JavaMailSender mailSender;
    private final EmailVerificationProperties properties;

    public SmtpVerificationEmailAdapter(JavaMailSender mailSender, EmailVerificationProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void sendVerificationCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.from());
        message.setTo(email);
        message.setSubject("ATA AI - confirmacao de e-mail");
        message.setText("Seu codigo de confirmacao do ATA AI e: " + code
                + "\nEle expira em 5 minutos. Se voce nao solicitou este codigo, ignore esta mensagem.");
        mailSender.send(message);
    }
}

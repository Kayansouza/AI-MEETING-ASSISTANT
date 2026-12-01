package com.meetingassistant.identity.adapter.out.security;

import com.meetingassistant.config.EmailVerificationProperties;
import com.meetingassistant.identity.application.port.out.VerificationCodeHasher;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class HmacVerificationCodeAdapter implements VerificationCodeHasher {

    private final SecretKeySpec key;

    public HmacVerificationCodeAdapter(EmailVerificationProperties properties) {
        this.key = new SecretKeySpec(properties.decodedPepper(), "HmacSHA256");
    }

    @Override
    public String hash(UUID userId, String code) {
        return HexFormat.of().formatHex(mac(userId, code));
    }

    @Override
    public boolean matches(UUID userId, String code, String expectedHash) {
        return MessageDigest.isEqual(mac(userId, code), HexFormat.of().parseHex(expectedHash));
    }

    private byte[] mac(UUID userId, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            return mac.doFinal((userId + ":" + code).getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("HMAC-SHA-256 is not available", exception);
        }
    }
}

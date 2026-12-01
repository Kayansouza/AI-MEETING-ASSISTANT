package com.meetingassistant.identity.adapter.in.web;

import com.meetingassistant.identity.adapter.in.web.dto.AuthResponse;
import com.meetingassistant.identity.adapter.in.web.dto.LoginRequest;
import com.meetingassistant.identity.adapter.in.web.dto.RegistrationResponse;
import com.meetingassistant.identity.adapter.in.web.dto.RefreshRequest;
import com.meetingassistant.identity.adapter.in.web.dto.RegisterRequest;
import com.meetingassistant.identity.adapter.in.web.dto.VerificationEmailRequest;
import com.meetingassistant.identity.adapter.in.web.dto.VerificationRequest;
import com.meetingassistant.identity.application.AuthService;
import com.meetingassistant.identity.application.EmailVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(AuthService authService, EmailVerificationService emailVerificationService) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.accepted()
                .body(emailVerificationService.register(request.email(), request.password()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
    }

    @PostMapping("/verification/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmEmail(@Valid @RequestBody VerificationRequest request) {
        emailVerificationService.confirm(request.email(), request.code());
    }

    @PostMapping("/verification/resend")
    public ResponseEntity<RegistrationResponse> resendVerification(
            @Valid @RequestBody VerificationEmailRequest request) {
        return ResponseEntity.accepted().body(emailVerificationService.resend(request.email()));
    }
}

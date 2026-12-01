package com.meetingassistant.identity.application;

import com.meetingassistant.config.JwtProperties;
import com.meetingassistant.identity.adapter.in.web.dto.AuthResponse;
import com.meetingassistant.identity.adapter.in.web.dto.LoginRequest;
import com.meetingassistant.identity.adapter.in.web.dto.UserResponse;
import com.meetingassistant.identity.adapter.out.security.UserPrincipal;
import com.meetingassistant.identity.application.port.out.AccessTokenIssuer;
import com.meetingassistant.identity.application.port.out.RefreshSessionRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.domain.AccountUser;
import com.meetingassistant.identity.domain.CorporateEmailPolicy;
import com.meetingassistant.identity.domain.RefreshSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final UserAccountRepository users;
    private final RefreshSessionRepository refreshSessions;
    private final AuthenticationManager authenticationManager;
    private final AccessTokenIssuer accessTokenIssuer;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    public AuthService(
            UserAccountRepository users,
            RefreshSessionRepository refreshSessions,
            AuthenticationManager authenticationManager,
            AccessTokenIssuer accessTokenIssuer,
            JwtProperties jwtProperties,
            SecureRandom secureRandom,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.users = users;
        this.refreshSessions = refreshSessions;
        this.authenticationManager = authenticationManager;
        this.accessTokenIssuer = accessTokenIssuer;
        this.jwtProperties = jwtProperties;
        this.secureRandom = secureRandom;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        if (!CorporateEmailPolicy.accepts(email) || exceedsBcryptByteLimit(request.password())) {
            throw new InvalidCredentialsException();
        }
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        AccountUser user = users.findById(principal.userId())
                .filter(account -> account.enabled() && account.emailVerified())
                .orElseThrow(InvalidCredentialsException::new);
        return createAuthResponse(user, UUID.randomUUID());
    }

    public AuthResponse refresh(String rawRefreshToken) {
        RotationResult result = transactionTemplate.execute(status -> rotateToken(rawRefreshToken));
        if (result == null || result.response() == null) {
            throw new InvalidRefreshTokenException();
        }
        return result.response();
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        refreshSessions.revokeByTokenHash(hashToken(rawRefreshToken), clock.instant());
    }

    private RotationResult rotateToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return new RotationResult(null);
        }

        Instant now = clock.instant();
        RefreshSession current = refreshSessions.findByTokenHashForUpdate(hashToken(rawRefreshToken))
                .orElse(null);
        if (current == null) {
            return new RotationResult(null);
        }
        if (current.isRevoked()) {
            refreshSessions.revokeFamily(current.familyId(), now);
            return new RotationResult(null);
        }
        if (current.isExpiredAt(now)) {
            return new RotationResult(null);
        }

        AccountUser user = users.findById(current.userId())
                .filter(AccountUser::enabled)
                .orElse(null);
        if (user == null || !CorporateEmailPolicy.accepts(user.email())
                || !user.emailVerified()) {
            if (user != null && !user.emailVerified()) {
                LOGGER.warn("Refresh denied for unverified accountId={}", user.id());
            }
            refreshSessions.revokeFamily(current.familyId(), now);
            return new RotationResult(null);
        }

        refreshSessions.save(current.revoke(now));
        return new RotationResult(createAuthResponse(user, current.familyId()));
    }

    private AuthResponse createAuthResponse(AccountUser user, UUID familyId) {
        Instant now = clock.instant();
        String rawRefreshToken = generateOpaqueToken();
        RefreshSession session = new RefreshSession(
                UUID.randomUUID(),
                user.id(),
                hashToken(rawRefreshToken),
                familyId,
                now,
                now.plus(jwtProperties.refreshTokenTtl()),
                null);
        refreshSessions.save(session);
        return new AuthResponse(
                accessTokenIssuer.issue(user),
                rawRefreshToken,
                "Bearer",
                jwtProperties.accessTokenTtl().toSeconds(),
                toUserResponse(user));
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean exceedsBcryptByteLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }

    private static UserResponse toUserResponse(AccountUser user) {
        return new UserResponse(user.id(), user.email(), user.role());
    }

    private record RotationResult(AuthResponse response) {
    }
}

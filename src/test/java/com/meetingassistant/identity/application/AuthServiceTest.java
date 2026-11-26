package com.meetingassistant.identity.application;

import com.meetingassistant.config.JwtProperties;
import com.meetingassistant.identity.adapter.in.web.dto.AuthResponse;
import com.meetingassistant.identity.adapter.in.web.dto.LoginRequest;
import com.meetingassistant.identity.adapter.in.web.dto.RegisterRequest;
import com.meetingassistant.identity.application.port.out.AccessTokenIssuer;
import com.meetingassistant.identity.application.port.out.RefreshSessionRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.domain.AccountRole;
import com.meetingassistant.identity.domain.AccountUser;
import com.meetingassistant.identity.domain.RefreshSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Mock
    private UserAccountRepository users;
    @Mock
    private RefreshSessionRepository refreshSessions;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private AccessTokenIssuer accessTokenIssuer;
    @Mock
    private PlatformTransactionManager transactionManager;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                users,
                refreshSessions,
                passwordEncoder,
                authenticationManager,
                accessTokenIssuer,
                new JwtProperties("dGVzdC1zZWNyZXQ=", "meeting-assistant", "meeting-assistant-api",
                        Duration.ofMinutes(15), Duration.ofDays(30)),
                new java.security.SecureRandom(),
                Clock.fixed(NOW, ZoneOffset.UTC),
                transactionManager);
    }

    @Test
    void registerNormalizesEmailAndAlwaysAssignsUserRole() {
        when(users.existsByEmail("person@telefonica.com")).thenReturn(false);
        when(passwordEncoder.encode("Aa1!xxxx"))
                .thenReturn("$2a$12$encoded-password-hash");
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = authService.register(new RegisterRequest(" Person@Telefonica.com ",
                "Aa1!xxxx"));

        ArgumentCaptor<AccountUser> userCaptor = ArgumentCaptor.forClass(AccountUser.class);
        verify(users).save(userCaptor.capture());
        assertEquals("person@telefonica.com", userCaptor.getValue().email());
        assertEquals(AccountRole.USER, userCaptor.getValue().role());
        assertEquals("$2a$12$encoded-password-hash", userCaptor.getValue().passwordHash());
        assertEquals("person@telefonica.com", response.email());
    }

    @Test
    void registrationRejectsOtherDomainsAndTheirSubdomains() {
        assertThrows(InvalidCorporateEmailException.class,
                () -> authService.register(new RegisterRequest("person@example.com", "Correct-Horse-123")));
        assertThrows(InvalidCorporateEmailException.class,
                () -> authService.register(new RegisterRequest("person@sub.telefonica.com", "Correct-Horse-123")));
    }

    @Test
    void registrationRejectsPasswordsMissingComplexityOrMinimumLength() {
        assertThrows(PasswordPolicyViolationException.class,
                () -> authService.register(new RegisterRequest("person@telefonica.com", "lowercase1!")));
        assertThrows(PasswordPolicyViolationException.class,
                () -> authService.register(new RegisterRequest("person@telefonica.com", "Aa1!xyz")));
    }

    @Test
    void registrationRejectsPasswordsOverBcryptUtf8ByteLimitWithoutEncoding() {
        String password = "Aa1!" + "é".repeat(35);

        assertThrows(PasswordTooLongException.class,
                () -> authService.register(new RegisterRequest("person@telefonica.com", password)));
        verify(passwordEncoder, org.mockito.Mockito.never()).encode(any());
    }

    @Test
    void registrationAcceptsPasswordAtBcryptUtf8ByteLimit() {
        String password = "Aa1!" + "x".repeat(68);
        when(users.existsByEmail("person@telefonica.com")).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("$2a$12$encoded-password-hash");
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(new RegisterRequest("person@telefonica.com", password));

        verify(passwordEncoder).encode(password);
    }

    @Test
    void loginRejectsOverLimitPasswordBeforeBcryptCanTruncateIt() {
        String password = "Aa1!" + "x".repeat(69);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("person@telefonica.com", password)));

        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void refreshRotatesTokenAndPersistsOnlyItsHash() throws Exception {
        stubTransactionManager();
        String oldToken = "opaque-refresh-token-from-client";
        String oldHash = hash(oldToken);
        UUID userId = UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        AccountUser user = new AccountUser(userId, "person@telefonica.com", "bcrypt-hash",
                AccountRole.MANAGER, true, NOW.minusSeconds(60));
        RefreshSession activeSession = new RefreshSession(UUID.randomUUID(), userId, oldHash, familyId,
                NOW.minusSeconds(10), NOW.plusSeconds(3600), null);
        when(refreshSessions.findByTokenHashForUpdate(oldHash)).thenReturn(Optional.of(activeSession));
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(refreshSessions.save(any(RefreshSession.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accessTokenIssuer.issue(user)).thenReturn("signed-jwt");

        AuthResponse response = authService.refresh(oldToken);

        assertEquals("signed-jwt", response.accessToken());
        assertNotNull(response.refreshToken());
        assertNotEquals(oldToken, response.refreshToken());
        ArgumentCaptor<RefreshSession> sessionCaptor = ArgumentCaptor.forClass(RefreshSession.class);
        verify(refreshSessions, org.mockito.Mockito.times(2)).save(sessionCaptor.capture());
        assertEquals(NOW, sessionCaptor.getAllValues().get(0).revokedAt());
        assertNotEquals(response.refreshToken(), sessionCaptor.getAllValues().get(1).tokenHash());
        assertEquals(64, sessionCaptor.getAllValues().get(1).tokenHash().length());
    }

    @Test
    void replayingRevokedRefreshTokenRevokesItsEntireFamily() throws Exception {
        stubTransactionManager();
        String oldToken = "replayed-refresh-token";
        UUID userId = UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        RefreshSession revokedSession = new RefreshSession(UUID.randomUUID(), userId, hash(oldToken), familyId,
                NOW.minusSeconds(60), NOW.plusSeconds(3600), NOW.minusSeconds(1));
        when(refreshSessions.findByTokenHashForUpdate(hash(oldToken))).thenReturn(Optional.of(revokedSession));

        org.junit.jupiter.api.Assertions.assertThrows(
                InvalidRefreshTokenException.class, () -> authService.refresh(oldToken));

        verify(refreshSessions).revokeFamily(eq(familyId), eq(NOW));
    }

    @Test
    void refreshRejectsAndRevokesSessionsForNonCorporateAccounts() throws Exception {
        stubTransactionManager();
        String oldToken = "non-corporate-refresh-token";
        UUID userId = UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        AccountUser user = new AccountUser(userId, "person@example.com", "bcrypt-hash",
                AccountRole.USER, true, NOW.minusSeconds(60));
        RefreshSession session = new RefreshSession(UUID.randomUUID(), userId, hash(oldToken), familyId,
                NOW.minusSeconds(10), NOW.plusSeconds(3600), null);
        when(refreshSessions.findByTokenHashForUpdate(hash(oldToken))).thenReturn(Optional.of(session));
        when(users.findById(userId)).thenReturn(Optional.of(user));

        assertThrows(InvalidRefreshTokenException.class, () -> authService.refresh(oldToken));

        verify(refreshSessions).revokeFamily(eq(familyId), eq(NOW));
    }

    private static String hash(String token) throws Exception {
        byte[] bytes = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(bytes);
    }

    private void stubTransactionManager() {
        doReturn(new SimpleTransactionStatus()).when(transactionManager)
                .getTransaction(any(TransactionDefinition.class));
        doNothing().when(transactionManager).commit(any());
    }
}

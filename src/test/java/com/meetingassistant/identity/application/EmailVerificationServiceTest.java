package com.meetingassistant.identity.application;

import com.meetingassistant.identity.adapter.out.security.VerificationCodeGenerator;
import com.meetingassistant.identity.application.port.out.EmailVerificationChallengeRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.application.port.out.VerificationCodeHasher;
import com.meetingassistant.identity.application.port.out.VerificationEmailSender;
import com.meetingassistant.identity.domain.AccountRole;
import com.meetingassistant.identity.domain.AccountUser;
import com.meetingassistant.identity.domain.EmailVerificationChallenge;
import com.meetingassistant.identity.domain.VerificationChallengeStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final String EMAIL = "person@telefonica.com";

    @Mock
    private UserAccountRepository users;
    @Mock
    private EmailVerificationChallengeRepository challenges;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private VerificationCodeGenerator codeGenerator;
    @Mock
    private VerificationCodeHasher codeHasher;
    @Mock
    private VerificationEmailSender emailSender;
    @Mock
    private PlatformTransactionManager transactionManager;

    private EmailVerificationService service;

    @BeforeEach
    void setUp() {
        doReturn(new SimpleTransactionStatus()).when(transactionManager)
                .getTransaction(any(TransactionDefinition.class));
        service = new EmailVerificationService(
                users,
                challenges,
                passwordEncoder,
                codeGenerator,
                codeHasher,
                emailSender,
                Clock.fixed(NOW, ZoneOffset.UTC),
                transactionManager);
    }

    @Test
    void registrationCreatesPendingAccountAndSendsCodeWithoutReturningIt() {
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Correct-Horse-123")).thenReturn("bcrypt-hash");
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(codeGenerator.generate()).thenReturn("007042");
        when(codeHasher.hash(any(UUID.class), eq("007042"))).thenReturn("hmac-code-hash");
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.register("Person@Telefonica.com", "Correct-Horse-123");

        ArgumentCaptor<AccountUser> userCaptor = ArgumentCaptor.forClass(AccountUser.class);
        verify(users).save(userCaptor.capture());
        assertFalse(userCaptor.getValue().emailVerified());
        assertEquals(AccountRole.USER, userCaptor.getValue().role());
        assertEquals("person@telefonica.com", userCaptor.getValue().email());

        ArgumentCaptor<EmailVerificationChallenge> challengeCaptor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        EmailVerificationChallenge challenge = challengeCaptor.getValue();
        assertEquals("hmac-code-hash", challenge.codeHash());
        assertEquals(NOW.plus(Duration.ofMinutes(5)), challenge.expiresAt());
        assertEquals(VerificationChallengeStatus.PENDING_DELIVERY, challenge.status());

        verify(emailSender).sendVerificationCode(EMAIL, "007042");
        assertEquals("PENDING_VERIFICATION", response.status());
        assertFalse(response.toString().contains("007042"));
        assertFalse(response.toString().contains("hmac-code-hash"));
    }

    @Test
    void expiryWindowStartsWhenEmailIsSent() {
        MutableClock clock = new MutableClock(NOW);
        service = new EmailVerificationService(
                users, challenges, passwordEncoder, codeGenerator, codeHasher, emailSender, clock, transactionManager);
        AtomicReference<EmailVerificationChallenge> storedChallenge = new AtomicReference<>();
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Correct-Horse-123")).thenReturn("bcrypt-hash");
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(codeGenerator.generate()).thenReturn("007042");
        when(codeHasher.hash(any(UUID.class), eq("007042"))).thenReturn("hmac-code-hash");
        when(challenges.save(any(EmailVerificationChallenge.class))).thenAnswer(invocation -> {
            EmailVerificationChallenge challenge = invocation.getArgument(0);
            storedChallenge.set(challenge);
            return challenge;
        });
        when(challenges.findByIdForUpdate(any(UUID.class)))
                .thenAnswer(invocation -> Optional.of(storedChallenge.get()));
        org.mockito.Mockito.doAnswer(invocation -> {
            clock.set(NOW.plusSeconds(17));
            return null;
        }).when(emailSender).sendVerificationCode(eq(EMAIL), anyString());

        service.register(EMAIL, "Correct-Horse-123");

        assertEquals(NOW.plusSeconds(17), storedChallenge.get().sentAt());
        assertEquals(NOW.plusSeconds(317), storedChallenge.get().expiresAt());
    }

    @Test
    void validCodeConfirmsAccountAndConsumesChallenge() {
        AccountUser user = pendingUser();
        EmailVerificationChallenge challenge = activeChallenge(user.id(), NOW.plusSeconds(1));
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(user));
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(challenge));
        when(codeHasher.matches(user.id(), "007042", challenge.codeHash())).thenReturn(true);
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.confirm(EMAIL, "007042");

        ArgumentCaptor<EmailVerificationChallenge> challengeCaptor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        assertEquals(VerificationChallengeStatus.CONSUMED, challengeCaptor.getValue().status());
        assertEquals(NOW, challengeCaptor.getValue().consumedAt());
        ArgumentCaptor<AccountUser> userCaptor = ArgumentCaptor.forClass(AccountUser.class);
        verify(users).save(userCaptor.capture());
        assertTrueVerifiedAt(userCaptor.getValue(), NOW);
    }

    @Test
    void pendingDeliveryChallengeCanBeConfirmedIfSentMarkerWasNotPersisted() {
        AccountUser user = pendingUser();
        EmailVerificationChallenge challenge = new EmailVerificationChallenge(
                UUID.randomUUID(), user.id(), "stored-hmac", NOW.minusSeconds(10), NOW.plusSeconds(1),
                0, VerificationChallengeStatus.PENDING_DELIVERY, null, null, null);
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(user));
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(challenge));
        when(codeHasher.matches(user.id(), "007042", challenge.codeHash())).thenReturn(true);
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.confirm(EMAIL, "007042");

        ArgumentCaptor<EmailVerificationChallenge> challengeCaptor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        assertEquals(VerificationChallengeStatus.CONSUMED, challengeCaptor.getValue().status());
    }

    @Test
    void invalidCodeIncrementsAttemptAndExpiredAtBoundaryIsRejected() {
        AccountUser user = pendingUser();
        EmailVerificationChallenge active = activeChallenge(user.id(), NOW.plusSeconds(1));
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(user));
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(active));
        when(codeHasher.matches(user.id(), "111111", active.codeHash())).thenReturn(false);
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertThrows(VerificationFailedException.class, () -> service.confirm(EMAIL, "111111"));

        ArgumentCaptor<EmailVerificationChallenge> challengeCaptor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        assertEquals(1, challengeCaptor.getValue().failedAttempts());

        EmailVerificationChallenge expired = activeChallenge(user.id(), NOW);
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(expired));
        assertThrows(VerificationFailedException.class, () -> service.confirm(EMAIL, "007042"));
        verify(codeHasher, never()).matches(user.id(), "007042", expired.codeHash());
    }

    @Test
    void fifthInvalidAttemptInvalidatesChallengeAndSendLimitSuppressesFurtherMail() {
        AccountUser user = pendingUser();
        EmailVerificationChallenge fifthAttempt = new EmailVerificationChallenge(
                UUID.randomUUID(), user.id(), "stored-hmac", NOW.minusSeconds(10), NOW.plusSeconds(10),
                4, VerificationChallengeStatus.SENT, NOW.minusSeconds(10), null, null);
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(user));
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(fifthAttempt));
        when(codeHasher.matches(user.id(), "111111", fifthAttempt.codeHash())).thenReturn(false);
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        assertThrows(VerificationFailedException.class, () -> service.confirm(EMAIL, "111111"));
        ArgumentCaptor<EmailVerificationChallenge> attemptCaptor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges).save(attemptCaptor.capture());
        assertEquals(5, attemptCaptor.getValue().failedAttempts());
        assertEquals(VerificationChallengeStatus.INVALIDATED, attemptCaptor.getValue().status());

        when(challenges.findLatestForUpdate(user.id())).thenReturn(Optional.of(
                new EmailVerificationChallenge(UUID.randomUUID(), user.id(), "stored-hmac",
                        NOW.minusSeconds(30), NOW.plusSeconds(270), 0,
                        VerificationChallengeStatus.SENT, NOW.minusSeconds(30), null, null)));
        when(challenges.countCreatedSince(user.id(), NOW.minus(Duration.ofHours(1)))).thenReturn(5L);
        service.resend(EMAIL);
        verify(emailSender, never()).sendVerificationCode(anyString(), anyString());
    }

    @Test
    void resendAtTwentyNineSecondsIsSuppressedAndAtThirtySecondsIsAllowed() {
        AccountUser user = pendingUser();
        EmailVerificationChallenge sent = activeChallenge(user.id(), NOW.plusSeconds(100));
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(user));
        when(challenges.findLatestForUpdate(user.id())).thenReturn(Optional.of(
                new EmailVerificationChallenge(sent.id(), sent.userId(), sent.codeHash(),
                        NOW.minusSeconds(40), NOW.plusSeconds(260), 0,
                        VerificationChallengeStatus.SENT, NOW.minusMillis(29_999), null, null)));

        service.resend(EMAIL);
        verify(emailSender, never()).sendVerificationCode(anyString(), anyString());

        when(challenges.findLatestForUpdate(user.id())).thenReturn(Optional.of(
                new EmailVerificationChallenge(sent.id(), sent.userId(), sent.codeHash(),
                        NOW.minusSeconds(40), NOW.plusSeconds(260), 0,
                        VerificationChallengeStatus.SENT, NOW.minusSeconds(30), null, null)));
        when(challenges.countCreatedSince(user.id(), NOW.minus(Duration.ofHours(1)))).thenReturn(1L);
        when(challenges.findActiveForUpdate(user.id())).thenReturn(Optional.of(sent));
        when(challenges.save(any(EmailVerificationChallenge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(codeGenerator.generate()).thenReturn("123456");
        when(codeHasher.hash(user.id(), "123456")).thenReturn("new-hmac");

        service.resend(EMAIL);
        verify(emailSender).sendVerificationCode(EMAIL, "123456");
        ArgumentCaptor<EmailVerificationChallenge> captor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges, org.mockito.Mockito.times(2)).save(captor.capture());
        assertEquals(VerificationChallengeStatus.INVALIDATED, captor.getAllValues().get(0).status());
        assertEquals(VerificationChallengeStatus.PENDING_DELIVERY, captor.getAllValues().get(1).status());
    }

    @Test
    void failedEmailDeliveryLeavesAccountPendingAndInvalidatesUnsentChallenge() {
        AtomicReference<EmailVerificationChallenge> storedChallenge = new AtomicReference<>();
        when(users.findByEmailForUpdate(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Correct-Horse-123")).thenReturn("bcrypt-hash");
        when(users.save(any(AccountUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(codeGenerator.generate()).thenReturn("042007");
        when(codeHasher.hash(any(UUID.class), eq("042007"))).thenReturn("hmac-hash");
        when(challenges.save(any(EmailVerificationChallenge.class))).thenAnswer(invocation -> {
            EmailVerificationChallenge challenge = invocation.getArgument(0);
            storedChallenge.set(challenge);
            return challenge;
        });
        when(challenges.findByIdForUpdate(any(UUID.class)))
                .thenAnswer(invocation -> Optional.of(storedChallenge.get()));
        doThrow(new MailSendException("mail transport failed"))
                .when(emailSender).sendVerificationCode(EMAIL, "042007");

        var response = service.register(EMAIL, "Correct-Horse-123");

        assertEquals("PENDING_VERIFICATION", response.status());
        ArgumentCaptor<EmailVerificationChallenge> captor =
                ArgumentCaptor.forClass(EmailVerificationChallenge.class);
        verify(challenges, org.mockito.Mockito.atLeast(2)).save(captor.capture());
        assertEquals(VerificationChallengeStatus.DELIVERY_FAILED,
                captor.getAllValues().get(captor.getAllValues().size() - 1).status());
        assertFalse(response.toString().contains("042007"));
    }

    private static AccountUser pendingUser() {
        return new AccountUser(UUID.randomUUID(), EMAIL, "bcrypt-hash", AccountRole.USER,
                true, NOW.minusSeconds(60), false, null);
    }

    private static EmailVerificationChallenge activeChallenge(UUID userId, Instant expiresAt) {
        return new EmailVerificationChallenge(UUID.randomUUID(), userId, "stored-hmac", NOW.minusSeconds(10),
                expiresAt, 0, VerificationChallengeStatus.SENT, NOW.minusSeconds(10), null, null);
    }

    private static void assertTrueVerifiedAt(AccountUser user, Instant expected) {
        org.junit.jupiter.api.Assertions.assertTrue(user.emailVerified());
        assertEquals(expected, user.emailVerifiedAt());
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            current = initial;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            if (!ZoneOffset.UTC.equals(zone)) {
                throw new UnsupportedOperationException("This test clock supports UTC only");
            }
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }

        private void set(Instant instant) {
            current = instant;
        }
    }
}

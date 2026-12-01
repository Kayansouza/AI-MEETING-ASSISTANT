package com.meetingassistant.identity.application;

import com.meetingassistant.identity.adapter.in.web.dto.RegistrationResponse;
import com.meetingassistant.identity.adapter.out.security.VerificationCodeGenerator;
import com.meetingassistant.identity.application.port.out.EmailVerificationChallengeRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.application.port.out.VerificationCodeHasher;
import com.meetingassistant.identity.application.port.out.VerificationEmailSender;
import com.meetingassistant.identity.domain.AccountRole;
import com.meetingassistant.identity.domain.AccountUser;
import com.meetingassistant.identity.domain.EmailVerificationChallenge;
import com.meetingassistant.identity.domain.VerificationChallengeStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class EmailVerificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailVerificationService.class);
    private static final Duration CODE_LIFETIME = Duration.ofMinutes(5);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(30);
    private static final Duration SEND_WINDOW = Duration.ofHours(1);
    private static final int MAX_ATTEMPTS_PER_CHALLENGE = 5;
    private static final int MAX_SENDS_PER_WINDOW = 5;
    private static final RegistrationResponse ACCEPTED = new RegistrationResponse(
            "PENDING_VERIFICATION",
            "If the account can be created, verification instructions will be sent to the supplied address.");

    private final UserAccountRepository users;
    private final EmailVerificationChallengeRepository challenges;
    private final PasswordEncoder passwordEncoder;
    private final VerificationCodeGenerator codeGenerator;
    private final VerificationCodeHasher codeHasher;
    private final VerificationEmailSender emailSender;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    public EmailVerificationService(
            UserAccountRepository users,
            EmailVerificationChallengeRepository challenges,
            PasswordEncoder passwordEncoder,
            VerificationCodeGenerator codeGenerator,
            VerificationCodeHasher codeHasher,
            VerificationEmailSender emailSender,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.users = users;
        this.challenges = challenges;
        this.passwordEncoder = passwordEncoder;
        this.codeGenerator = codeGenerator;
        this.codeHasher = codeHasher;
        this.emailSender = emailSender;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public RegistrationResponse register(String emailInput, String rawPassword) {
        String email = RegistrationCredentialPolicy.normalizeAndValidateEmail(emailInput);
        RegistrationCredentialPolicy.validatePassword(rawPassword);

        DeliveryCommand command;
        try {
            command = transactionTemplate.execute(status -> createPendingAccount(email, rawPassword));
        } catch (DataIntegrityViolationException exception) {
            if (users.existsByEmail(email)) {
                return ACCEPTED;
            }
            throw exception;
        }
        dispatch(command);
        return ACCEPTED;
    }

    public RegistrationResponse resend(String emailInput) {
        if (emailInput == null || !com.meetingassistant.identity.domain.CorporateEmailPolicy.accepts(emailInput)) {
            return ACCEPTED;
        }
        String email = emailInput.trim().toLowerCase(java.util.Locale.ROOT);
        DeliveryCommand command = transactionTemplate.execute(status -> createResend(email));
        dispatch(command);
        return ACCEPTED;
    }

    public void confirm(String emailInput, String code) {
        if (emailInput == null || !com.meetingassistant.identity.domain.CorporateEmailPolicy.accepts(emailInput)) {
            throw new VerificationFailedException();
        }
        String email = emailInput.trim().toLowerCase(java.util.Locale.ROOT);
        Boolean confirmed = transactionTemplate.execute(status -> confirmInTransaction(email, code));
        if (!Boolean.TRUE.equals(confirmed)) {
            throw new VerificationFailedException();
        }
    }

    private DeliveryCommand createPendingAccount(String email, String rawPassword) {
        if (users.findByEmailForUpdate(email).isPresent()) {
            return null;
        }
        Instant now = clock.instant();
        AccountUser user = new AccountUser(
                UUID.randomUUID(),
                email,
                passwordEncoder.encode(rawPassword),
                AccountRole.USER,
                true,
                now,
                false,
                null);
        users.save(user);
        return createChallenge(user, now);
    }

    private DeliveryCommand createResend(String email) {
        AccountUser user = users.findByEmailForUpdate(email).orElse(null);
        if (user == null || !user.enabled() || user.emailVerified()) {
            return null;
        }

        Instant now = clock.instant();
        EmailVerificationChallenge latest = challenges.findLatestForUpdate(user.id()).orElse(null);
        Instant lastDeliveryAt = latest == null ? null
                : latest.sentAt() == null ? latest.createdAt() : latest.sentAt();
        if (lastDeliveryAt != null && now.isBefore(lastDeliveryAt.plus(RESEND_COOLDOWN))) {
            return null;
        }
        if (challenges.countCreatedSince(user.id(), now.minus(SEND_WINDOW)) >= MAX_SENDS_PER_WINDOW) {
            return null;
        }
        invalidateActiveChallenge(user.id(), now);
        return createChallenge(user, now);
    }

    private Boolean confirmInTransaction(String email, String code) {
        AccountUser user = users.findByEmailForUpdate(email).orElse(null);
        if (user == null || !user.enabled() || user.emailVerified()) {
            return false;
        }

        Instant now = clock.instant();
        EmailVerificationChallenge challenge = challenges.findActiveForUpdate(user.id()).orElse(null);
        if (challenge == null) {
            return false;
        }
        if (challenge.isExpiredAt(now)) {
            challenges.save(challenge.invalidate(now));
            LOGGER.info("Email verification challenge expired for accountId={}", user.id());
            return false;
        }
        if (!codeHasher.matches(user.id(), code, challenge.codeHash())) {
            EmailVerificationChallenge failedAttempt =
                    challenge.recordFailedAttempt(now, MAX_ATTEMPTS_PER_CHALLENGE);
            challenges.save(failedAttempt);
            LOGGER.warn("Email verification code rejected for accountId={}, attempts={}",
                    user.id(), failedAttempt.failedAttempts());
            return false;
        }

        challenges.save(challenge.consume(now));
        users.save(user.verifyEmail(now));
        LOGGER.info("Corporate email verification completed for accountId={}", user.id());
        return true;
    }

    private DeliveryCommand createChallenge(AccountUser user, Instant now) {
        String code = codeGenerator.generate();
        EmailVerificationChallenge challenge = new EmailVerificationChallenge(
                UUID.randomUUID(),
                user.id(),
                codeHasher.hash(user.id(), code),
                now,
                now.plus(CODE_LIFETIME),
                0,
                VerificationChallengeStatus.PENDING_DELIVERY,
                null,
                null,
                null);
        challenges.save(challenge);
        LOGGER.info("Email verification challenge created for accountId={}", user.id());
        return new DeliveryCommand(challenge.id(), user.id(), user.email(), code);
    }

    private void invalidateActiveChallenge(UUID userId, Instant now) {
        challenges.findActiveForUpdate(userId)
                .ifPresent(challenge -> {
                    challenges.save(challenge.invalidate(now));
                    LOGGER.info("Previous email verification challenge invalidated for accountId={}", userId);
                });
    }

    private void dispatch(DeliveryCommand command) {
        if (command == null) {
            return;
        }
        try {
            emailSender.sendVerificationCode(command.email(), command.code());
            transactionTemplate.execute(status -> {
                challenges.findByIdForUpdate(command.challengeId())
                        .filter(EmailVerificationChallenge::isActive)
                        .filter(challenge -> challenge.status() == VerificationChallengeStatus.PENDING_DELIVERY)
                        .ifPresent(challenge -> {
                            challenges.save(challenge.markSent(clock.instant(), CODE_LIFETIME));
                            LOGGER.info("Verification email sent for accountId={}", command.userId());
                        });
                return null;
            });
        } catch (MailException exception) {
            transactionTemplate.execute(status -> {
                challenges.findByIdForUpdate(command.challengeId())
                        .filter(EmailVerificationChallenge::isActive)
                        .ifPresent(challenge -> challenges.save(challenge.markDeliveryFailed(clock.instant())));
                return null;
            });
            LOGGER.warn("Verification email delivery failed for accountId={}", command.userId());
        }
    }

    private record DeliveryCommand(UUID challengeId, UUID userId, String email, String code) {
    }
}

package com.meetingassistant.identity.application;

import com.meetingassistant.identity.domain.CorporateEmailPolicy;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

public final class RegistrationCredentialPolicy {

    private RegistrationCredentialPolicy() {
    }

    public static String normalizeAndValidateEmail(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (!CorporateEmailPolicy.accepts(normalized)) {
            throw new InvalidCorporateEmailException();
        }
        return normalized;
    }

    public static void validatePassword(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordTooLongException();
        }
        int[] codePoints = password.codePoints().toArray();
        if (codePoints.length < 8) {
            throw new PasswordPolicyViolationException("Password must contain at least 8 characters");
        }

        boolean hasUppercase = Arrays.stream(codePoints).anyMatch(Character::isUpperCase);
        boolean hasLowercase = Arrays.stream(codePoints).anyMatch(Character::isLowerCase);
        boolean hasNumber = Arrays.stream(codePoints).anyMatch(Character::isDigit);
        boolean hasSpecial = Arrays.stream(codePoints).anyMatch(RegistrationCredentialPolicy::isSpecialCharacter);
        if (!hasUppercase || !hasLowercase || !hasNumber || !hasSpecial) {
            throw new PasswordPolicyViolationException(
                    "Password must include an uppercase letter, a lowercase letter, a number, "
                            + "and a special character");
        }
    }

    private static boolean isSpecialCharacter(int codePoint) {
        return !Character.isLetterOrDigit(codePoint)
                && !Character.isWhitespace(codePoint)
                && !Character.isISOControl(codePoint);
    }
}

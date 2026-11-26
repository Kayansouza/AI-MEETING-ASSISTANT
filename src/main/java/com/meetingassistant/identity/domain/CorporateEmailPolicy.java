package com.meetingassistant.identity.domain;

import java.util.Locale;

public final class CorporateEmailPolicy {

    private CorporateEmailPolicy() {
    }

    public static boolean accepts(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        int atIndex = normalized.lastIndexOf('@');
        return atIndex > 0
                && atIndex == normalized.indexOf('@')
                && normalized.substring(atIndex + 1).equals("telefonica.com");
    }
}

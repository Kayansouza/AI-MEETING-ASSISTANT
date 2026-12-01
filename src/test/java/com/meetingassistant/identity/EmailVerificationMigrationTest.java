package com.meetingassistant.identity;

import org.flywaydb.core.Flyway;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EmailVerificationMigrationTest {

    @Test
    void migrationMarksExistingAccountsUnverifiedAndRevokesTheirRefreshSessions() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:email-verification-" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");

        Flyway.configure()
                .dataSource(dataSource)
                .target("1")
                .load()
                .migrate();

        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO users (id, email, password_hash, role, enabled, created_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, userId, "existing@telefonica.com", "bcrypt-hash", "USER", true);
        jdbc.update("""
                INSERT INTO refresh_sessions
                    (id, user_id, token_hash, family_id, created_at, expires_at)
                VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, DATEADD('HOUR', 1, CURRENT_TIMESTAMP))
                """, sessionId, userId, "a".repeat(64), UUID.randomUUID());

        Flyway.configure().dataSource(dataSource).load().migrate();

        Boolean verified = jdbc.queryForObject(
                "SELECT email_verified FROM users WHERE id = ?", Boolean.class, userId);
        assertEquals(Boolean.FALSE, verified);
        assertNotNull(jdbc.queryForObject(
                "SELECT revoked_at FROM refresh_sessions WHERE id = ?", java.time.OffsetDateTime.class, sessionId));
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM email_verification_challenges", Integer.class));
    }
}

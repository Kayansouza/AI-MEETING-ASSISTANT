package com.meetingassistant.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetingassistant.identity.application.port.out.RefreshSessionRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.application.port.out.VerificationEmailSender;
import com.meetingassistant.identity.domain.RefreshSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private RefreshSessionRepository refreshSessionRepository;
    @MockitoBean
    private VerificationEmailSender verificationEmailSender;

    @BeforeEach
    void resetEmailSender() {
        reset(verificationEmailSender);
        doNothing().when(verificationEmailSender).sendVerificationCode(anyString(), anyString());
    }

    @Test
    void legacyJwtWithoutVerifiedClaimIsRejected() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("meeting-assistant")
                .subject("legacy@telefonica.com")
                .audience(List.of("meeting-assistant-api"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(120))
                .claim("roles", List.of("ADMIN"))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        mockMvc.perform(get("/api/v1/admin/resource")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationAccepts72Utf8BytesAndRejectsLongerPasswords() throws Exception {
        String exactLimitEmail = "bcrypt-limit-" + UUID.randomUUID() + "@telefonica.com";
        String exactLimitPassword = "Aa1!" + "é".repeat(34);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(exactLimitEmail, exactLimitPassword)))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"over-limit-%s@telefonica.com","password":"%s"}
                                """.formatted(UUID.randomUUID(), exactLimitPassword + "x")))
                .andExpect(status().isBadRequest());
        verify(verificationEmailSender, times(1)).sendVerificationCode(anyString(), anyString());
    }

    @Test
    void registrationConfirmationAndAuthFlowWorkAndUserCannotAccessAdminRoutes() throws Exception {
        String email = "security-flow-" + UUID.randomUUID() + "@telefonica.com";
        String password = "Correct-Horse-123";

        MvcResult registrationResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"))
                .andReturn();
        String registrationBody = registrationResult.getResponse().getContentAsString();
        assertFalse(registrationBody.contains("accessToken"));
        assertFalse(registrationBody.contains("refreshToken"));
        assertFalse(registrationBody.contains("code"));

        String duplicateRegistrationBody = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(registrationBody, duplicateRegistrationBody);

        org.mockito.ArgumentCaptor<String> codeCaptor =
                org.mockito.ArgumentCaptor.forClass(String.class);
        verify(verificationEmailSender).sendVerificationCode(
                org.mockito.ArgumentMatchers.eq(email), codeCaptor.capture());
        String verificationCode = codeCaptor.getValue();
        String invalidVerificationCode = String.format(Locale.ROOT, "%06d",
                (Integer.parseInt(verificationCode) + 1) % 1_000_000);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"person@sub.telefonica.com","password":"Correct-Horse-123"}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"person@telefonica.com","password":"lowercase1!"}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"person@telefonica.com","password":"%s"}
                                """.formatted("Aa1!" + "é".repeat(35))))
                .andExpect(status().isBadRequest());
        verify(verificationEmailSender, times(1)).sendVerificationCode(anyString(), anyString());

        mockMvc.perform(post("/api/v1/auth/verification/resend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s"}
                                """.formatted(email)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"));
        verify(verificationEmailSender, times(1)).sendVerificationCode(anyString(), anyString());
        String missingAccountResendBody = mockMvc.perform(post("/api/v1/auth/verification/resend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"absent-%s@telefonica.com"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(registrationBody, missingAccountResendBody);

        String preexistingRefreshToken = "synthetic-pending-account-refresh-token";
        var pendingAccount = userAccountRepository.findByEmail(email).orElseThrow();
        Instant sessionCreatedAt = Instant.now();
        refreshSessionRepository.save(new RefreshSession(
                UUID.randomUUID(),
                pendingAccount.id(),
                hashToken(preexistingRefreshToken),
                UUID.randomUUID(),
                sessionCreatedAt,
                sessionCreatedAt.plus(Duration.ofHours(1)),
                null));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(preexistingRefreshToken)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"legacy-refresh-token"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/verification/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","code":"%s"}
                                """.formatted(email, invalidVerificationCode)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/verification/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","code":"%s"}
                                """.formatted(email, verificationCode)))
                .andExpect(status().isNoContent());
        String verifiedAccountResendBody = mockMvc.perform(post("/api/v1/auth/verification/resend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s"}
                                """.formatted(email)))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(registrationBody, verifiedAccountResendBody);
        verify(verificationEmailSender, times(1)).sendVerificationCode(anyString(), anyString());
        mockMvc.perform(post("/api/v1/auth/verification/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","code":"%s"}
                                """.formatted(email, verificationCode)))
                .andExpect(status().isBadRequest());

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode login = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = login.get("accessToken").asText();
        String refreshToken = login.get("refreshToken").asText();
        assertNotNull(accessToken);

        mockMvc.perform(get("/api/v1/admin/resource"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/resource")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andReturn();
        String rotatedToken = objectMapper.readTree(refreshResult.getResponse().getContentAsString())
                .get("refreshToken").asText();
        assertNotEquals(refreshToken, rotatedToken);
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(rotatedToken)))
                .andExpect(status().isUnauthorized());
    }

    private static String hashToken(String token) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8)));
    }
}

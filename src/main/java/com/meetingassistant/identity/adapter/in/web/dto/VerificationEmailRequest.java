package com.meetingassistant.identity.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerificationEmailRequest(
        @NotBlank @Email @Size(max = 320) String email) {
}

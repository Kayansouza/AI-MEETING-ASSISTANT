package com.meetingassistant.identity.adapter.in.web.dto;

import com.meetingassistant.identity.domain.AccountRole;

import java.util.UUID;

public record UserResponse(UUID id, String email, AccountRole role) {
}

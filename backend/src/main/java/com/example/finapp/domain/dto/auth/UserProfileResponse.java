package com.example.finapp.domain.dto.auth;

import com.example.finapp.domain.enums.Role;

import java.time.Instant;

public record UserProfileResponse(
  Long id,
  String name,
  String email,
  Role role,
  String status,
  boolean mfaEnabled,
  Instant createdAt
) {}

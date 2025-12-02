package com.example.finapp.domain.dto.admin;

import com.example.finapp.domain.enums.Role;
import com.example.finapp.domain.enums.UserStatus;
import java.time.Instant;

public record UserAdminResponse(
  Long id, String name, String email, Role role, UserStatus status, Instant createdAt
) {}

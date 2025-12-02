package com.example.finapp.domain.dto.admin;

import com.example.finapp.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(@NotNull Role role) {}

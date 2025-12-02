package com.example.finapp.domain.dto.admin;

import com.example.finapp.domain.enums.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserStatus status) {}

package com.example.finapp.domain.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MfaRecoveryLoginRequest(
  @NotBlank String mfaToken,
  @NotBlank @Size(min = 8, max = 64) String recoveryCode
) {}

package com.example.finapp.domain.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MfaDisableRequest(
  @NotBlank @Size(min = 8, max = 64)
  String password,
  @NotBlank
  @Pattern(regexp="\\d{6}", message="OTP must be 6 digits")
  String code
) {}

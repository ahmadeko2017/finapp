package com.example.finapp.domain.dto.auth;

import java.util.List;

public record MfaRecoveryGenerateResponse(
  List<String> codes
) {}

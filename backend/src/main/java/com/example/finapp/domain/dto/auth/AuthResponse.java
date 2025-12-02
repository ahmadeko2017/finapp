package com.example.finapp.domain.dto.auth;

public record AuthResponse(
  String accessToken,
  String refreshToken,
  String tokenType,
  Boolean mfaRequired,
  String mfaToken
) {
  public static AuthResponse success(String access, String refresh) {
    return new AuthResponse(access, refresh, "Bearer", false, null);
  }
  public static AuthResponse mfaRequired(String mfaToken) {
    return new AuthResponse(null, null, "Bearer", true, mfaToken);
  }
}

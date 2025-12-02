package com.example.finapp.service;

import com.example.finapp.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginRateLimiterServiceTest {

  @Test
  void blocksAfterTooManyAttempts() {
    LoginRateLimiterService s = new LoginRateLimiterService();
    String key = "user@example.com";
    for (int i = 0; i < 5; i++) {
      s.checkLoginAllowed(key);
    }
    assertThrows(ApiException.class, () -> s.checkLoginAllowed(key));
  }
}

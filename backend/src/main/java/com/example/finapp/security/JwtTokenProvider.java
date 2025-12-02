package com.example.finapp.security;

import com.example.finapp.config.JwtConfig;
import com.example.finapp.domain.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
  private final JwtConfig jwtConfig;

  private SecretKey key() {
    return Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
  }

  public String generateAccessToken(Long userId, String email, Role role) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(jwtConfig.getAccessTtlMinutes() * 60);
    return Jwts.builder()
      .subject(String.valueOf(userId))
      .claim("email", email)
      .claim("role", role.name())
      .issuedAt(Date.from(now))
      .expiration(Date.from(exp))
      .signWith(key())
      .compact();
  }

  public String generateRefreshToken(Long userId, String jti) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(jwtConfig.getRefreshTtlDays() * 24 * 3600);
    return Jwts.builder()
      .subject(String.valueOf(userId))
      .id(jti)
      .issuedAt(Date.from(now))
      .expiration(Date.from(exp))
      .signWith(key())
      .compact();
  }

  /** Short-lived pre-auth token for MFA step-2 */
  public String generateMfaToken(Long userId, String email) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(5 * 60);
    return Jwts.builder()
      .subject(String.valueOf(userId))
      .claim("email", email)
      .claim("type", "MFA")
      .issuedAt(Date.from(now))
      .expiration(Date.from(exp))
      .signWith(key())
      .compact();
  }

  public Claims parse(String token) {
    return Jwts.parser().verifyWith(key()).build()
      .parseSignedClaims(token).getPayload();
  }

  public boolean isValid(String token) {
    try { parse(token); return true; }
    catch (Exception e) { return false; }
  }
}

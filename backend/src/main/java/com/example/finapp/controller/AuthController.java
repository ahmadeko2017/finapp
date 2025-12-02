package com.example.finapp.controller;

import com.example.finapp.domain.dto.auth.*;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.AuthService;
import com.example.finapp.service.MfaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name="Auth")
public class AuthController {
  private final AuthService authService;
  private final UserRepository userRepo;
  private final MfaService mfaService;

  @PostMapping("/register")
  @Operation(summary="Register new user")
  public void register(@Valid @RequestBody RegisterRequest req) {
    authService.register(req);
  }

  @PostMapping("/login")
  @Operation(summary="Login step-1 (password). May require MFA.")
  public AuthResponse login(@Valid @RequestBody LoginRequest req) {
    return authService.login(req);
  }

  @PostMapping("/mfa/login")
  @Operation(summary="Login step-2 with TOTP")
  public AuthResponse loginMfa(@Valid @RequestBody MfaLoginRequest req) {
    return authService.loginMfa(req);
  }

  @PostMapping("/mfa/login-recovery")
  @Operation(summary="Login step-2 with MFA recovery code")
  public AuthResponse loginMfaRecovery(@Valid @RequestBody MfaRecoveryLoginRequest req) {
    return authService.loginMfaRecovery(req);
  }

  @PostMapping("/refresh")
  @Operation(summary="Refresh access token with rotation")
  public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
    return authService.refresh(req);
  }

  @PostMapping("/logout")
  @Operation(summary="Logout and revoke all refresh tokens")
  public void logout(@AuthenticationPrincipal UserPrincipal principal) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    authService.logout(u);
  }

  @GetMapping("/me")
  @Operation(summary="Get current user profile")
  public UserProfileResponse me(@AuthenticationPrincipal UserPrincipal principal) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    return authService.me(u);
  }

  @PostMapping("/mfa/setup")
  @Operation(summary="Begin MFA setup - returns secret and otpauth URI")
  public MfaSetupResponse beginMfa(@AuthenticationPrincipal UserPrincipal principal) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    return mfaService.beginSetup(u);
  }

  @PostMapping("/mfa/verify-setup")
  @Operation(summary="Verify MFA setup and enable MFA")
  public void verifyMfa(@AuthenticationPrincipal UserPrincipal principal,
                        @Valid @RequestBody MfaVerifyRequest req) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    mfaService.verifySetup(u, req.code());
  }

  @PostMapping("/mfa/disable")
  @Operation(summary="Disable MFA using password + OTP")
  public void disableMfa(@AuthenticationPrincipal UserPrincipal principal,
                         @Valid @RequestBody MfaDisableRequest req) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    authService.disableMfa(u, req);
  }

  @PostMapping("/mfa/recovery/generate")
  @Operation(summary="Generate MFA recovery codes (one-time view)")
  public MfaRecoveryGenerateResponse generateRecoveryCodes(@AuthenticationPrincipal UserPrincipal principal) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    return authService.generateRecoveryCodes(u);
  }
}

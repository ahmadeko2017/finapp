package com.example.finapp.service;

import com.example.finapp.domain.dto.auth.*;
import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.entity.Wallet;
import com.example.finapp.domain.enums.Role;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.repository.WalletRepository;
import com.example.finapp.security.JwtTokenProvider;
import com.example.finapp.util.DataMaskingUtil; // Tambahan untuk masking
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final MfaService mfaService;
    private final AuditLogService auditLogService;
    private final LoginRateLimiterService loginRateLimiter;
    private final RecoveryCodeService recoveryCodeService;

    private final int maxFailedAttempts = 5;
    private final Duration lockDuration = Duration.ofMinutes(15);

    @Transactional
    public void register(RegisterRequest req) {
        String maskedEmail = DataMaskingUtil.maskEmail(req.email());
        log.info("Attempting registration for email: {}", maskedEmail);

        if (userRepo.existsByEmail(req.email())) {
            log.warn("Registration failed: Email {} already exists.", maskedEmail);
            throw ApiException.badRequest("EMAIL_EXISTS", "Email already registered");
        }
        User u = new User();
        u.setName(req.name());
        u.setEmail(req.email().toLowerCase());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRole(Role.USER);
        userRepo.save(u);

        Wallet w = new Wallet();
        w.setUser(u);
        walletRepo.save(w);

        log.info("SUCCESS: User ID {} registered and Wallet created.", u.getId());
        auditLogService.log(u, "REGISTER", u.getId(),
                "{\"email\":\"" + u.getEmail() + "\"}");
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String maskedEmail = DataMaskingUtil.maskEmail(req.email());
        log.info("Login attempt started for email: {}", maskedEmail);
        String emailKey = req.email().toLowerCase();

        try {
            loginRateLimiter.checkLoginAllowed(emailKey);
        } catch (ApiException e) {
            log.warn("Login rate limited for email: {}", maskedEmail);
            throw e;
        }

        User u = userRepo.findByEmail(emailKey)
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found for email: {}", maskedEmail);
                    return ApiException.unauthorized("INVALID_CREDENTIALS", "Invalid credentials");
                });

        Instant now = Instant.now();
        if (u.getLockedUntil() != null && now.isBefore(u.getLockedUntil())) {
            log.warn("Login blocked: Account ID {} is locked until {}", u.getId(), u.getLockedUntil());
            throw ApiException.forbidden("ACCOUNT_LOCKED",
                    "Account is locked until " + u.getLockedUntil());
        }

        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            int failed = u.getFailedLoginAttempts() + 1;
            u.setFailedLoginAttempts(failed);
            log.warn("Login failed for user ID {}. Failed attempts: {}", u.getId(), failed);

            if (failed >= maxFailedAttempts) {
                u.setLockedUntil(now.plus(lockDuration));
                log.error("CRITICAL: Account ID {} locked due to {} failed attempts.", u.getId(), failed);
                auditLogService.log(u, "ACCOUNT_LOCKED", u.getId(),
                        "{\"reason\":\"too_many_failed_password\"}");
            }
            userRepo.save(u);
            throw ApiException.unauthorized("INVALID_CREDENTIALS", "Invalid credentials");
        }

        if (u.getStatus().name().equals("SUSPENDED")) {
            log.warn("Login rejected: User ID {} is suspended.", u.getId());
            throw ApiException.forbidden("USER_SUSPENDED", "User is suspended");
        }

        u.setFailedLoginAttempts(0);
        u.setLockedUntil(null);
        userRepo.save(u);

        log.info("User ID {} authenticated successfully.", u.getId());

        if (u.isMfaEnabled()) {
            String mfaToken = tokenProvider.generateMfaToken(u.getId(), u.getEmail());
            log.info("User ID {} requires MFA.", u.getId());
            auditLogService.log(u, "LOGIN_MFA_REQUIRED", u.getId(), null);
            return AuthResponse.mfaRequired(mfaToken);
        }

        return issueTokens(u, "LOGIN");
    }

    public AuthResponse loginMfa(MfaLoginRequest req) {
        log.info("MFA verification attempt started.");

        try {
            loginRateLimiter.checkLoginAllowed("mfa-" + req.mfaToken().hashCode());
        } catch (ApiException e) {
            log.warn("MFA login rate limited.");
            throw e;
        }

        if (!tokenProvider.isValid(req.mfaToken())) {
            log.warn("MFA login failed: Invalid MFA token format.");
            throw ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
        }
        Claims c = tokenProvider.parse(req.mfaToken());
        if (!"MFA".equals(c.get("type", String.class))) {
            log.warn("MFA login failed: Token type mismatch.");
            throw ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
        }

        Long userId = Long.valueOf(c.getSubject());
        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.warn("MFA login failed: User ID {} not found.", userId);
                    return ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
                });

        mfaService.verifyLoginOrThrow(u, req.code());
        log.info("SUCCESS: User ID {} logged in via MFA.", u.getId());
        return issueTokens(u, "LOGIN_MFA");
    }

    public AuthResponse loginMfaRecovery(MfaRecoveryLoginRequest req) {
        log.info("MFA Recovery login attempt started.");

        try {
            loginRateLimiter.checkLoginAllowed("mfa-recovery-" + req.mfaToken().hashCode());
        } catch (ApiException e) {
            log.warn("MFA recovery login rate limited.");
            throw e;
        }

        if (!tokenProvider.isValid(req.mfaToken())) {
            log.warn("MFA recovery login failed: Invalid MFA token format.");
            throw ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
        }
        Claims c = tokenProvider.parse(req.mfaToken());
        if (!"MFA".equals(c.get("type", String.class))) {
            log.warn("MFA recovery login failed: Token type mismatch.");
            throw ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
        }

        Long userId = Long.valueOf(c.getSubject());
        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.warn("MFA recovery login failed: User ID {} not found.", userId);
                    return ApiException.unauthorized("INVALID_MFA_TOKEN", "Invalid MFA token");
                });

        recoveryCodeService.useCodeOrThrow(u, req.recoveryCode());
        log.info("SUCCESS: User ID {} logged in via MFA Recovery Code.", u.getId());
        return issueTokens(u, "LOGIN_MFA_RECOVERY");
    }

    public AuthResponse refresh(RefreshRequest req) {
        if (!tokenProvider.isValid(req.refreshToken())) {
            log.warn("Token refresh failed: Invalid refresh token format.");
            throw ApiException.unauthorized("INVALID_REFRESH", "Invalid refresh token");
        }

        var claims = tokenProvider.parse(req.refreshToken());
        Long userId = Long.valueOf(claims.getSubject());
        String jti = claims.getId();

        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Token refresh failed: User ID {} not found.", userId);
                    return ApiException.unauthorized("INVALID_REFRESH", "Invalid refresh token");
                });

        var stored = refreshTokenService.validateOrThrow(u, jti, req.refreshToken());
        refreshTokenService.revoke(stored);

        String access = tokenProvider.generateAccessToken(u.getId(), u.getEmail(), u.getRole());

        String newJti = java.util.UUID.randomUUID().toString().replace("-", "");
        String refresh = tokenProvider.generateRefreshToken(u.getId(), newJti);
        refreshTokenService.store(u, newJti, refresh);

        log.info("SUCCESS: Tokens refreshed for User ID {}.", u.getId());
        return AuthResponse.success(access, refresh);
    }

    public void logout(User actor) {
        refreshTokenService.revokeAll(actor);
        log.info("User ID {} logged out.", actor.getId());
        auditLogService.log(actor, "LOGOUT", actor.getId(), null);
    }

    private AuthResponse issueTokens(User u, String auditAction) {
        String access = tokenProvider.generateAccessToken(u.getId(), u.getEmail(), u.getRole());
        String jti = java.util.UUID.randomUUID().toString().replace("-", "");
        String refresh = tokenProvider.generateRefreshToken(u.getId(), jti);
        refreshTokenService.store(u, jti, refresh);

        log.info("Tokens issued for User ID {} with action: {}", u.getId(), auditAction);
        auditLogService.log(u, auditAction, u.getId(), null);
        return AuthResponse.success(access, refresh);
    }

    public UserProfileResponse me(User user) {
        log.debug("Fetching profile for User ID {}", user.getId());
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus().name(),
                user.isMfaEnabled(),
                user.getCreatedAt()
        );
    }

    @Transactional
    public void disableMfa(User user, MfaDisableRequest req) {
        // 🛑 Password Masking
        String maskedPassword = DataMaskingUtil.getPasswordMask();
        log.warn("User ID {} attempting to disable MFA. Password (Masked): {}", user.getId(), maskedPassword);

        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            log.warn("MFA disable failed: Invalid password for User ID {}", user.getId());
            throw ApiException.unauthorized("INVALID_PASSWORD", "Invalid password");
        }
        mfaService.disable(user, req.code());
        log.info("SUCCESS: MFA disabled for User ID {}", user.getId());
        auditLogService.log(user, "MFA_DISABLED", user.getId(), null);
    }

    @Transactional
    public MfaRecoveryGenerateResponse generateRecoveryCodes(User user) {
        log.warn("User ID {} generating new MFA recovery codes.", user.getId());
        var codes = recoveryCodeService.generateCodes(user, 8);
        log.info("SUCCESS: {} recovery codes generated for User ID {}", codes.size(), user.getId());
        auditLogService.log(user, "MFA_RECOVERY_CODES_GENERATED", user.getId(), null);
        return new MfaRecoveryGenerateResponse(codes);
    }
}
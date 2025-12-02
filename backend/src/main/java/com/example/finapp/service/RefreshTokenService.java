package com.example.finapp.service;

import com.example.finapp.config.JwtConfig;
import com.example.finapp.domain.entity.RefreshToken;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class RefreshTokenService {
    private final RefreshTokenRepository repo;
    private final JwtConfig jwtConfig;
    private final PasswordEncoder encoder;

    /** Store refresh token hash with the given jti (for rotation). */
    public RefreshToken store(User user, String jti, String rawToken) {
        log.info("Storing new Refresh Token (JTI: {}) for User ID {}", jti, user.getId());

        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setJti(jti);
        // JANGAN PERNAH log rawToken!
        rt.setTokenHash(encoder.encode(rawToken));
        rt.setExpiresAt(Instant.now().plusSeconds(jwtConfig.getRefreshTtlDays() * 24 * 3600));

        log.debug("RefreshToken stored for User ID {} until {}", user.getId(), rt.getExpiresAt());
        return repo.save(rt);
    }

    /** Validate refresh token against stored hash + status. */
    public RefreshToken validateOrThrow(User user, String jti, String rawToken) {
        log.debug("Validating Refresh Token JTI {} for User ID {}", jti, user.getId());

        RefreshToken rt = repo.findByJti(jti)
                .orElseThrow(() -> {
                    log.warn("Validation failed: Refresh Token JTI {} not found.", jti);
                    return ApiException.unauthorized("INVALID_REFRESH", "Invalid refresh token");
                });

        if (!rt.getUser().getId().equals(user.getId())) {
            log.warn("Validation failed: JTI {} belongs to User ID {} but attempted by User ID {}", jti, rt.getUser().getId(), user.getId());
            throw ApiException.unauthorized("INVALID_REFRESH", "Invalid refresh token");
        }

        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            log.warn("Validation failed: Refresh Token JTI {} is revoked ({}) or expired ({}).",
                    jti, rt.isRevoked(), rt.getExpiresAt());
            throw ApiException.unauthorized("INVALID_REFRESH", "Refresh token expired/revoked");
        }

        // Perbandingan Hash (sensitif)
        if (!encoder.matches(rawToken, rt.getTokenHash())) {
            log.warn("Validation failed: Raw token hash mismatch for JTI {}", jti);
            // PENTING: Pertimbangkan untuk MENCABUT SEMUA token pengguna jika terjadi hash mismatch
            // untuk mencegah serangan Replay atau Pencurian Token (Security Best Practice: Revoke All)
            throw ApiException.unauthorized("INVALID_REFRESH", "Invalid refresh token");
        }

        log.info("SUCCESS: Refresh Token JTI {} validated for User ID {}", jti, user.getId());
        return rt;
    }

    public void revoke(RefreshToken rt) {
        log.warn("Revoking single Refresh Token JTI {} for User ID {}", rt.getJti(), rt.getUser().getId());
        rt.setRevokedAt(Instant.now());
        repo.save(rt);
    }

    public long revokeAll(User user) {
        long revokedCount = repo.deleteByUser(user);
        log.warn("Revoking ALL {} refresh tokens for User ID {}", revokedCount, user.getId());
        return revokedCount;
    }
}
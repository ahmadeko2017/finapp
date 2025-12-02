package com.example.finapp.service;

import com.example.finapp.domain.dto.auth.MfaSetupResponse;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrDataFactory;
import dev.samstevens.totp.code.HashingAlgorithm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class MfaService {
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final TimeProvider timeProvider = new SystemTimeProvider();
    private final CodeVerifier verifier = new DefaultCodeVerifier(new DefaultCodeGenerator(), timeProvider);
    private final QrDataFactory qrFactory = new QrDataFactory(
            HashingAlgorithm.SHA1,  // algoritma standar Google Authenticator
            300,                    // width QR
            300                     // height QR
    );


    @Transactional
    public MfaSetupResponse beginSetup(User user) {
        log.info("MFA setup initiated for User ID {}", user.getId());
        String secret = secretGenerator.generate();

        // JANGAN PERNAH LOG secret MENTAH
        log.debug("MFA secret generated for User ID {}. Length: {}", user.getId(), secret.length());

        user.setMfaSecret(secret);
        user.setMfaEnabled(false); // not enabled until verified
        userRepo.save(user);

        QrData data = qrFactory.newBuilder()
                .label(user.getEmail())
                .secret(secret)
                .issuer("FinApp")
                .build();

        auditLogService.log(user, "MFA_SETUP_INIT", user.getId(), null);
        return new MfaSetupResponse(secret, data.getUri());
    }

    @Transactional
    public void verifySetup(User user, String code) {
        log.info("MFA setup verification attempt for User ID {}", user.getId());
        if (user.getMfaSecret() == null) {
            log.warn("MFA setup failed: Secret not initialized for User ID {}", user.getId());
            throw ApiException.badRequest("MFA_NOT_SETUP", "MFA not initialized");
        }
        if (!verifier.isValidCode(user.getMfaSecret(), code)) {
            log.warn("MFA setup failed: Invalid OTP code for User ID {}", user.getId());
            throw ApiException.badRequest("INVALID_OTP", "Invalid OTP code");
        }
        user.setMfaEnabled(true);
        userRepo.save(user);
        log.info("SUCCESS: MFA enabled for User ID {}", user.getId());
        auditLogService.log(user, "MFA_ENABLED", user.getId(), null);
    }

    public void verifyLoginOrThrow(User user, String code) {
        log.debug("Verifying MFA login code for User ID {}", user.getId());
        if (!user.isMfaEnabled() || user.getMfaSecret() == null) {
            log.warn("MFA login check failed: MFA not enabled for User ID {}", user.getId());
            throw ApiException.badRequest("MFA_NOT_ENABLED", "MFA not enabled");
        }
        if (!verifier.isValidCode(user.getMfaSecret(), code)) {
            log.warn("MFA login failed: Invalid OTP code for User ID {}", user.getId());
            throw ApiException.unauthorized("INVALID_OTP", "Invalid OTP code");
        }
        log.debug("MFA login code valid for User ID {}", user.getId());
    }

    @Transactional
    public void disable(User user, String code) {
        log.warn("MFA disable attempt for User ID {}", user.getId());
        if (!user.isMfaEnabled() || user.getMfaSecret() == null) {
            log.warn("MFA disable failed: MFA not enabled for User ID {}", user.getId());
            throw ApiException.badRequest("MFA_NOT_ENABLED", "MFA not enabled");
        }
        if (!verifier.isValidCode(user.getMfaSecret(), code)) {
            log.warn("MFA disable failed: Invalid OTP code for User ID {}", user.getId());
            throw ApiException.unauthorized("INVALID_OTP", "Invalid OTP code");
        }
        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        userRepo.save(user);
        log.warn("CRITICAL: MFA disabled successfully for User ID {}", user.getId());
        auditLogService.log(user, "MFA_DISABLED", user.getId(), null);
    }

    @Transactional
    public void adminReset(User actor, User target) {
        log.warn("ADMIN ACTION: Actor ID {} resetting MFA for Target ID {}", actor.getId(), target.getId());
        target.setMfaEnabled(false);
        target.setMfaSecret(null);
        userRepo.save(target);
        log.info("SUCCESS: MFA reset by admin for Target ID {}", target.getId());
        auditLogService.log(actor, "MFA_RESET_ADMIN", target.getId(), null);
    }
}
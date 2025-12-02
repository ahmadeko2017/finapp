package com.example.finapp.service;

import com.example.finapp.domain.entity.MfaRecoveryCode;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.MfaRecoveryCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class RecoveryCodeService {
    private final MfaRecoveryCodeRepository repo;
    private final PasswordEncoder encoder;
    private final SecureRandom random = new SecureRandom();

    private String generateOne() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    @Transactional
    public List<String> generateCodes(User user, int count) {
        log.warn("User ID {} requesting generation of {} MFA recovery codes.", user.getId(), count);
        repo.deleteByUser(user);
        List<String> plainCodes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String code = generateOne();
            plainCodes.add(code);

            MfaRecoveryCode entity = new MfaRecoveryCode();
            entity.setUser(user);
            // Hanya hash yang disimpan dan di-log (DEBUG)
            entity.setCodeHash(encoder.encode(code));
            entity.setCreatedAt(Instant.now());
            entity.setUsed(false);
            repo.save(entity);
        }
        log.info("SUCCESS: {} new recovery codes generated and saved for User ID {}.", count, user.getId());
        // Codes dikirim sebagai list plainCodes ke pengguna, log jangan mencatat plain codes!
        return plainCodes;
    }

    @Transactional
    public void useCodeOrThrow(User user, String code) {
        log.warn("Attempting to use MFA recovery code for User ID {}", user.getId());
        List<MfaRecoveryCode> codes = repo.findByUserAndUsedIsFalse(user);

        if (codes.isEmpty()) {
            log.warn("Recovery code use failed for User ID {}: No valid codes remaining.", user.getId());
            throw ApiException.unauthorized("INVALID_RECOVERY_CODE", "Invalid or already used recovery code");
        }

        for (MfaRecoveryCode rc : codes) {
            if (encoder.matches(code, rc.getCodeHash())) {
                rc.setUsed(true);
                rc.setUsedAt(Instant.now());
                repo.save(rc);
                log.info("SUCCESS: MFA recovery code used by User ID {}. Hash ID: {}", user.getId(), rc.getId());
                return;
            }
        }
        log.warn("Recovery code use failed for User ID {}: Code did not match any stored hash.", user.getId());
        throw ApiException.unauthorized("INVALID_RECOVERY_CODE", "Invalid or already used recovery code");
    }
}
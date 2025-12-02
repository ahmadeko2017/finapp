package com.example.finapp.service;

import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.entity.Wallet;
import com.example.finapp.domain.enums.Role;
import com.example.finapp.domain.enums.UserStatus; // Asumsi Anda memiliki UserStatus
import com.example.finapp.repository.UserRepository;
import com.example.finapp.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class SeedService {
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final PasswordEncoder encoder;

    @Transactional
    public void run() {
        log.info("Starting database seeding process...");

        // Kunci untuk memastikan seeding hanya terjadi jika akun ADMIN belum ada
        if (userRepo.existsByEmail("admin@finapp.local")) {
            log.warn("Seeding skipped: Admin user already exists.");
            return;
        }

        // --- 1. SEED AKUN ADMIN ---
        createUserAndWallet(
                "Admin User",
                "admin@finapp.local",
                "Admin123!",
                Role.ADMIN,
                BigDecimal.valueOf(1000000)
        );
        log.info("SUCCESS: Admin account seeded.");

        // --- 2. SEED AKUN USER REGULER ---
        createUserAndWallet(
                "Regular User",
                "user@finapp.local",
                "User123!",
                Role.USER,
                BigDecimal.valueOf(100000)
        );
        log.info("SUCCESS: Regular User account seeded.");

        // --- 3. SEED AKUN AUDITOR ---
        createUserAndWallet(
                "Auditor",
                "auditor@finapp.local",
                "Audit123!",
                Role.AUDITOR,
                BigDecimal.ZERO // Auditor mungkin tidak perlu saldo
        );
        log.info("SUCCESS: Auditor account seeded.");

        log.info("Database seeding process completed successfully.");
    }

    /**
     * Helper method untuk membuat dan menyimpan User dan Wallet
     */
    private void createUserAndWallet(String name, String email, String password, Role role, BigDecimal initialBalance) {
        // 1. Buat dan Simpan User
        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Catatan: Password mentah tidak di-log, hanya status prosesnya
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);
        // user.setStatus(UserStatus.ACTIVE);
        userRepo.save(user);
        log.debug("User created: {} ({}) with initial balance {}", email, role, initialBalance);

        // 2. Buat dan Simpan Wallet
        Wallet w = new Wallet();
        w.setBalance(initialBalance);
        w.setUser(user); // Set relasi ke user yang baru saja disimpan
        walletRepo.save(w);
    }
}
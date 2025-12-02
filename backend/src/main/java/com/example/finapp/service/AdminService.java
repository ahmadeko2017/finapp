package com.example.finapp.service;

import com.example.finapp.domain.dto.admin.UserAdminResponse;
import com.example.finapp.domain.dto.admin.UpdateUserRoleRequest;
import com.example.finapp.domain.dto.admin.UpdateUserStatusRequest;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.util.DataMaskingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuditLogService auditLogService;

    public Page<UserAdminResponse> listUsers(Pageable pageable) {
        log.info("Admin listing users. Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return userRepo.findAll(pageable).map(u ->
                new UserAdminResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getStatus(), u.getCreatedAt())
        );
    }

    public User updateRole(User actor, Long userId, UpdateUserRoleRequest req) {
        log.warn("Aktor ID {} mencoba update role User ID {} menjadi: {}", actor.getId(), userId, req.role());
        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.error("Gagal update role: User ID {} tidak ditemukan.", userId);
                    return ApiException.notFound("USER_NOT_FOUND", "User not found");
                });
        u.setRole(req.role());
        userRepo.save(u);
        log.info("SUCCESS: User ID {} role diubah menjadi {} oleh Aktor ID {}", userId, req.role(), actor.getId());
        auditLogService.log(actor, "ROLE_CHANGE", userId, "{\"role\":\""+req.role()+"\"}");
        return u;
    }

    public User updateStatus(User actor, Long userId, UpdateUserStatusRequest req) {
        log.warn("Aktor ID {} mencoba update status User ID {} menjadi: {}", actor.getId(), userId, req.status());
        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.error("Gagal update status: User ID {} tidak ditemukan.", userId);
                    return ApiException.notFound("USER_NOT_FOUND", "User not found");
                });
        u.setStatus(req.status());
        userRepo.save(u);
        log.info("SUCCESS: User ID {} status diubah menjadi {} oleh Aktor ID {}", userId, req.status(), actor.getId());
        auditLogService.log(actor, "STATUS_CHANGE", userId, "{\"status\":\""+req.status()+"\"}");
        return u;
    }

    public void resetPassword(User actor, Long userId, String newPassword) {
        String maskedPassword = DataMaskingUtil.getPasswordMask();
        log.warn("Aktor ID {} memulai reset password untuk User ID {}. Password baru (Masked): {}", actor.getId(), userId, maskedPassword);
        User u = userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.error("Gagal reset password: User ID {} tidak ditemukan.", userId);
                    return ApiException.notFound("USER_NOT_FOUND", "User not found");
                });
        u.setPasswordHash(encoder.encode(newPassword));
        userRepo.save(u);
        log.info("SUCCESS: Password User ID {} berhasil di-reset oleh Aktor ID {}", userId, actor.getId());
        auditLogService.log(actor, "RESET_PASSWORD", userId, null);
    }
}
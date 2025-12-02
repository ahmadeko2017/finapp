package com.example.finapp.controller;

import com.example.finapp.domain.dto.admin.*;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.security.RbacService;
import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.AdminService;
import com.example.finapp.service.MfaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name="Admin")
public class AdminController {
  private final AdminService adminService;
  private final UserRepository userRepo;
  private final RbacService rbac;
  private final MfaService mfaService;

  private void ensureAdmin(UserPrincipal p) {
    if (!rbac.hasRole(p, com.example.finapp.domain.enums.Role.ADMIN)) {
      throw ApiException.forbidden("FORBIDDEN", "Admin role required");
    }
  }

  @GetMapping("/users")
  @Operation(summary="List users (admin)")
  public Page<UserAdminResponse> listUsers(@AuthenticationPrincipal UserPrincipal principal,
                                           @RequestParam(defaultValue="0") int page,
                                           @RequestParam(defaultValue="20") int size) {
    ensureAdmin(principal);
    Pageable pageable = PageRequest.of(page, size);
    return adminService.listUsers(pageable);
  }

  @PutMapping("/users/{id}/role")
  @Operation(summary="Change user role (admin)")
  public void updateRole(@AuthenticationPrincipal UserPrincipal principal,
                         @PathVariable Long id,
                         @Valid @RequestBody UpdateUserRoleRequest req) {
    ensureAdmin(principal);
    User actor = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    adminService.updateRole(actor, id, req);
  }

  @PutMapping("/users/{id}/status")
  @Operation(summary="Suspend/unsuspend user (admin)")
  public void updateStatus(@AuthenticationPrincipal UserPrincipal principal,
                           @PathVariable Long id,
                           @Valid @RequestBody UpdateUserStatusRequest req) {
    ensureAdmin(principal);
    User actor = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    adminService.updateStatus(actor, id, req);
  }

  @PostMapping("/users/{id}/reset-password")
  @Operation(summary="Reset user password (admin)")
  public void resetPassword(@AuthenticationPrincipal UserPrincipal principal,
                            @PathVariable Long id,
                            @Valid @RequestBody ResetPasswordRequest req) {
    ensureAdmin(principal);
    User actor = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    adminService.resetPassword(actor, id, req.newPassword());
  }

  @PostMapping("/users/{id}/mfa-reset")
  @Operation(summary="Admin reset MFA for a user")
  public void resetMfa(@AuthenticationPrincipal UserPrincipal principal,
                       @PathVariable Long id) {
    ensureAdmin(principal);
    User actor = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    User target = userRepo.findById(id)
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    mfaService.adminReset(actor, target);
  }
}

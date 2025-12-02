package com.example.finapp.controller;

import com.example.finapp.domain.dto.audit.AuditLogResponse;
import com.example.finapp.domain.entity.AuditLog;
import com.example.finapp.exception.ApiException;
import com.example.finapp.security.RbacService;
import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@Tag(name="Audit")
public class AuditLogController {
  private final AuditLogService auditService;
  private final RbacService rbac;

  @GetMapping
  @Operation(summary="List audit logs (admin/auditor)")
  public Page<AuditLogResponse> list(@AuthenticationPrincipal UserPrincipal principal,
                                     @RequestParam(defaultValue="0") int page,
                                     @RequestParam(defaultValue="20") int size) {
    if (!rbac.hasRole(principal,
        com.example.finapp.domain.enums.Role.ADMIN,
        com.example.finapp.domain.enums.Role.AUDITOR)) {
      throw ApiException.forbidden("FORBIDDEN", "Admin/Auditor role required");
    }
    Pageable pageable = PageRequest.of(page, size);
    return auditService.list(pageable).map(this::toResponse);
  }

  private AuditLogResponse toResponse(AuditLog a) {
    return new AuditLogResponse(
      a.getId(),
      a.getActor().getId(),
      a.getAction(),
      a.getTargetId(),
      a.getMetadataJson(),
      a.getCreatedAt()
    );
  }
}

package com.example.finapp.domain.dto.audit;

import java.time.Instant;

public record AuditLogResponse(
  Long id,
  Long actorId,
  String action,
  Long targetId,
  String metadataJson,
  Instant createdAt
) {}

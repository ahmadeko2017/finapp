package com.example.finapp.domain.dto.notification;

import java.time.Instant;

public record NotificationDto(
  String type,
  String message,
  Instant createdAt
) {}

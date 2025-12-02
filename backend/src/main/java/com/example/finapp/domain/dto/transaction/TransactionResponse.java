package com.example.finapp.domain.dto.transaction;

import com.example.finapp.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
  Long id,
  TransactionType type,
  BigDecimal amount,
  BigDecimal balanceAfter,
  Long counterpartyId,
  Instant createdAt
) {}

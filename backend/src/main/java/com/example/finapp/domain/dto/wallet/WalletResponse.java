package com.example.finapp.domain.dto.wallet;

import java.math.BigDecimal;

public record WalletResponse(Long userId, BigDecimal balance) {}

package com.example.finapp.service;

import com.example.finapp.domain.dto.wallet.WalletResponse;
import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.entity.Wallet;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class WalletService {
    private final WalletRepository repo;

    public Wallet getWallet(User user) {
        log.debug("Attempting to fetch wallet for User ID {}", user.getId());
        return repo.findByUser(user)
                .orElseThrow(() -> {
                    log.warn("Wallet not found for User ID {}", user.getId());
                    return ApiException.notFound("WALLET_NOT_FOUND", "Wallet not found");
                });
    }

    public WalletResponse me(User user) {
        log.info("Fetching user wallet details for User ID {}", user.getId());
        Wallet w = getWallet(user);
        log.debug("Wallet fetched successfully for User ID {}. Balance: {}", user.getId(), w.getBalance());
        return new WalletResponse(user.getId(), w.getBalance());
    }
}
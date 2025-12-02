package com.example.finapp.service;

import com.example.finapp.domain.dto.transaction.TopupRequest;
import com.example.finapp.domain.dto.transaction.TransferRequest;
import com.example.finapp.domain.entity.Transaction;
import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.enums.TransactionType;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.TransactionRepository;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.repository.WalletRepository;
import com.example.finapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class TransactionService {
    private final WalletRepository walletRepo;
    private final TransactionRepository trxRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public Transaction topup(User actor, TopupRequest req) {
        log.info("Topup initiated by User ID {} for amount: {}", actor.getId(), req.amount());
        var wallet = walletRepo.findByUser(actor)
                .orElseThrow(() -> {
                    log.error("Topup failed for User ID {}: Wallet not found.", actor.getId());
                    return ApiException.notFound("WALLET_NOT_FOUND", "Wallet not found");
                });

        BigDecimal oldBalance = wallet.getBalance();
        wallet.setBalance(wallet.getBalance().add(req.amount()));
        walletRepo.save(wallet);

        Transaction t = new Transaction();
        t.setUser(actor);
        t.setType(TransactionType.TOPUP);
        t.setAmount(req.amount());
        t.setBalanceAfter(wallet.getBalance());
        trxRepo.save(t);

        log.info("SUCCESS: Topup of {} for User ID {}. Old balance: {}, New balance: {}",
                req.amount(), actor.getId(), oldBalance, wallet.getBalance());

        auditLogService.log(actor, "TOPUP", actor.getId(),
                "{\"amount\":\""+req.amount()+"\"}");
        notificationService.notifyUser(actor.getId(),
                "TOPUP_SUCCESS",
                "Top-up sebesar " + req.amount() + " berhasil. Saldo saat ini: " + wallet.getBalance());
        return t;
    }

    @Transactional
    public void transfer(User actor, TransferRequest req) {
        log.info("Transfer initiated by User ID {} to User ID {} for amount: {}", actor.getId(), req.toUserId(), req.amount());

        if (actor.getId().equals(req.toUserId())) {
            log.warn("Transfer failed for User ID {}: Cannot transfer to self.", actor.getId());
            throw ApiException.badRequest("INVALID_TARGET", "Cannot transfer to self");
        }

        User toUser = userRepo.findById(req.toUserId())
                .orElseThrow(() -> {
                    log.warn("Transfer failed from User ID {}: Target User ID {} not found.", actor.getId(), req.toUserId());
                    return ApiException.notFound("USER_NOT_FOUND", "Target user not found");
                });

        var fromWallet = walletRepo.findByUser(actor)
                .orElseThrow(() -> {
                    log.error("Transfer failed for User ID {}: Sender wallet not found.", actor.getId());
                    return ApiException.notFound("WALLET_NOT_FOUND", "Wallet not found");
                });
        var toWallet = walletRepo.findByUser(toUser)
                .orElseThrow(() -> {
                    log.error("Transfer failed to User ID {}: Receiver wallet not found.", toUser.getId());
                    return ApiException.notFound("WALLET_NOT_FOUND", "Wallet not found");
                });

        BigDecimal amount = req.amount();
        BigDecimal fromOldBalance = fromWallet.getBalance();

        if (fromWallet.getBalance().compareTo(amount) < 0) {
            log.warn("Transfer failed from User ID {}: Insufficient balance. Available: {}, Required: {}",
                    actor.getId(), fromOldBalance, amount);
            throw ApiException.badRequest("INSUFFICIENT_BALANCE", "Insufficient balance");
        }

        // Debit sender
        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        walletRepo.save(fromWallet);
        Transaction out = new Transaction();
        out.setUser(actor);
        out.setType(TransactionType.TRANSFER_OUT);
        out.setAmount(amount);
        out.setBalanceAfter(fromWallet.getBalance());
        out.setCounterparty(toUser);
        trxRepo.save(out);
        log.debug("Transfer OUT recorded. Sender ID: {}, New Balance: {}", actor.getId(), fromWallet.getBalance());

        // Credit receiver
        BigDecimal toOldBalance = toWallet.getBalance();
        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepo.save(toWallet);
        Transaction in = new Transaction();
        in.setUser(toUser);
        in.setType(TransactionType.TRANSFER_IN);
        in.setAmount(amount);
        in.setBalanceAfter(toWallet.getBalance());
        in.setCounterparty(actor);
        trxRepo.save(in);
        log.debug("Transfer IN recorded. Receiver ID: {}, New Balance: {}", toUser.getId(), toWallet.getBalance());

        log.info("SUCCESS: Transfer of {} from User ID {} (New Bal: {}) to User ID {} (New Bal: {}) completed.",
                amount, actor.getId(), fromWallet.getBalance(), toUser.getId(), toWallet.getBalance());

        auditLogService.log(actor, "TRANSFER", toUser.getId(),
                "{\"amount\":\""+amount+"\",\"toUserId\":"+toUser.getId()+"}");

        // real-time notification ke pengirim dan penerima
        notificationService.notifyUser(actor.getId(),
                "TRANSFER_OUT_SUCCESS",
                "Transfer ke userId " + toUser.getId() + " sebesar " + amount +
                        " berhasil. Saldo saat ini: " + fromWallet.getBalance());
        notificationService.notifyUser(toUser.getId(),
                "TRANSFER_IN_SUCCESS",
                "Anda menerima transfer dari userId " + actor.getId() + " sebesar " + amount +
                        ". Saldo saat ini: " + toWallet.getBalance());
    }

    public Page<Transaction> listMyTransactions(User actor, Instant from, Instant to,
                                                TransactionType type, Pageable pageable) {
        log.info("User ID {} requesting transaction list. Type: {}, Page: {}", actor.getId(), type, pageable.getPageNumber());
        if (type == null) {
            return trxRepo.findByUserAndCreatedAtBetween(actor, from, to, pageable);
        }
        return trxRepo.findByUserAndTypeAndCreatedAtBetween(actor, type, from, to, pageable);
    }
}
package com.example.finapp.controller;

import com.example.finapp.domain.dto.transaction.TopupRequest;
import com.example.finapp.domain.dto.transaction.TransactionResponse;
import com.example.finapp.domain.dto.transaction.TransferRequest;
import com.example.finapp.domain.entity.Transaction;
import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.enums.TransactionType;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name="Transactions")
public class TransactionController {
  private final TransactionService trxService;
  private final UserRepository userRepo;

  @PostMapping("/topup")
  @Operation(summary="Top-up wallet balance")
  public TransactionResponse topup(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody TopupRequest req) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    Transaction t = trxService.topup(u, req);
    return toResponse(t);
  }

  @PostMapping("/transfer")
  @Operation(summary="Transfer balance to another user")
  public void transfer(@AuthenticationPrincipal UserPrincipal principal,
                       @Valid @RequestBody TransferRequest req) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    trxService.transfer(u, req);
  }

  @GetMapping
  @Operation(summary="List my transactions with filter and pagination")
  public Page<TransactionResponse> list(@AuthenticationPrincipal UserPrincipal principal,
                                        @RequestParam Optional<Long> fromEpochMs,
                                        @RequestParam Optional<Long> toEpochMs,
                                        @RequestParam Optional<TransactionType> type,
                                        @RequestParam(defaultValue="0") int page,
                                        @RequestParam(defaultValue="20") int size,
                                        @RequestParam(defaultValue="createdAt,desc") String sort) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));

    Instant from = fromEpochMs.map(Instant::ofEpochMilli).orElse(Instant.EPOCH);
    Instant to = toEpochMs.map(Instant::ofEpochMilli).orElse(Instant.now());

    String[] s = sort.split(",");
    Sort.Direction dir = (s.length > 1 && s[1].equalsIgnoreCase("asc")) ? Sort.Direction.ASC : Sort.Direction.DESC;
    Pageable pageable = PageRequest.of(page, size, Sort.by(dir, s[0]));

    return trxService.listMyTransactions(u, from, to, type.orElse(null), pageable)
      .map(this::toResponse);
  }

  private TransactionResponse toResponse(Transaction t) {
    return new TransactionResponse(
      t.getId(),
      t.getType(),
      t.getAmount(),
      t.getBalanceAfter(),
      t.getCounterpartyId(),
      t.getCreatedAt()
    );
  }
}

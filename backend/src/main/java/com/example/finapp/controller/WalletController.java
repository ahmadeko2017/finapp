package com.example.finapp.controller;

import com.example.finapp.domain.dto.wallet.WalletResponse;
import com.example.finapp.domain.entity.User;
import com.example.finapp.exception.ApiException;
import com.example.finapp.repository.UserRepository;
import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Tag(name="Wallet")
public class WalletController {
  private final WalletService walletService;
  private final UserRepository userRepo;

  @GetMapping("/me")
  @Operation(summary="Get my wallet and balance")
  public WalletResponse me(@AuthenticationPrincipal UserPrincipal principal) {
    User u = userRepo.findById(principal.getId())
      .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "User not found"));
    return walletService.me(u);
  }
}

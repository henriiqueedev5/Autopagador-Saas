package com.autopagador.controller;

import com.autopagador.dto.WalletCreditRequest;
import com.autopagador.entity.User;
import com.autopagador.entity.Wallet;
import com.autopagador.service.UserService;
import com.autopagador.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/wallets")
public class WalletController {
  private final WalletService walletService;
  private final UserService userService;

  public WalletController(WalletService walletService, UserService userService) {
    this.walletService = walletService;
    this.userService = userService;
  }

  @PostMapping("/{userId}/credit")
  public Wallet credit(@PathVariable Long userId, @Valid @RequestBody WalletCreditRequest request) {
    User user = userService.getById(userId);
    return walletService.credit(user, request.getAmount());
  }
}

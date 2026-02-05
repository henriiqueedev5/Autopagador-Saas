package com.autopagador.service;

import com.autopagador.entity.User;
import com.autopagador.entity.Wallet;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.WalletRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
  private final WalletRepository walletRepository;

  public WalletService(WalletRepository walletRepository) {
    this.walletRepository = walletRepository;
  }

  @Transactional
  public Wallet getOrCreate(User user) {
    return walletRepository.findByUserId(user.getId()).orElseGet(() -> {
      Wallet wallet = new Wallet();
      wallet.setUser(user);
      wallet.setBalance(BigDecimal.ZERO);
      wallet.setUpdatedAt(Instant.now());
      return walletRepository.save(wallet);
    });
  }

  @Transactional
  public Wallet credit(User user, BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Valor inválido");
    }
    Wallet wallet = getOrCreate(user);
    wallet.setBalance(wallet.getBalance().add(amount));
    wallet.setUpdatedAt(Instant.now());
    return walletRepository.save(wallet);
  }
}

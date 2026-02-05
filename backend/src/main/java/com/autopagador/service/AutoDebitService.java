package com.autopagador.service;

import com.autopagador.dto.AutoDebitResult;
import com.autopagador.entity.Payment;
import com.autopagador.entity.PaymentStatus;
import com.autopagador.entity.User;
import com.autopagador.entity.Wallet;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.PaymentRepository;
import com.autopagador.repository.WalletRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutoDebitService {
  private final PaymentRepository paymentRepository;
  private final WalletRepository walletRepository;
  private final PaymentService paymentService;

  public AutoDebitService(PaymentRepository paymentRepository,
                          WalletRepository walletRepository,
                          PaymentService paymentService) {
    this.paymentRepository = paymentRepository;
    this.walletRepository = walletRepository;
    this.paymentService = paymentService;
  }

  @Transactional
  public AutoDebitResult process(User user, List<Long> paymentIds) {
    Wallet wallet = walletRepository.findByUserId(user.getId())
      .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Saldo insuficiente"));

    BigDecimal startingBalance = wallet.getBalance();
    BigDecimal balance = startingBalance;
    List<Long> approved = new ArrayList<>();
    List<Long> skipped = new ArrayList<>();

    for (Long paymentId : paymentIds) {
      Payment payment = paymentRepository.findById(paymentId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cobrança não encontrada"));
      if (!payment.getUser().getId().equals(user.getId())) {
        throw new ApiException(HttpStatus.FORBIDDEN, "Acesso negado");
      }
      if (payment.getStatus() != PaymentStatus.PENDING) {
        skipped.add(paymentId);
        continue;
      }
      if (balance.compareTo(payment.getAmount()) < 0) {
        skipped.add(paymentId);
        continue;
      }
      balance = balance.subtract(payment.getAmount());
      paymentService.approveFromWallet(payment);
      approved.add(paymentId);
    }

    wallet.setBalance(balance);
    wallet.setUpdatedAt(Instant.now());
    walletRepository.save(wallet);

    return new AutoDebitResult(startingBalance, balance, approved, skipped);
  }
}

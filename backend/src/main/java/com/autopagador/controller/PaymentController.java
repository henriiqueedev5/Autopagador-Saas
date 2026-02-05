package com.autopagador.controller;

import com.autopagador.dto.AutoDebitRequest;
import com.autopagador.dto.AutoDebitResult;
import com.autopagador.dto.PaymentRequest;
import com.autopagador.dto.PaymentResponse;
import com.autopagador.entity.Payment;
import com.autopagador.service.AutoDebitService;
import com.autopagador.service.PaymentService;
import com.autopagador.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
  private final PaymentService paymentService;
  private final AutoDebitService autoDebitService;
  private final UserService userService;

  public PaymentController(PaymentService paymentService,
                           AutoDebitService autoDebitService,
                           UserService userService) {
    this.paymentService = paymentService;
    this.autoDebitService = autoDebitService;
    this.userService = userService;
  }

  @PostMapping
  public PaymentResponse create(@Valid @RequestBody PaymentRequest request, Authentication authentication) {
    Payment payment = paymentService.createPayment(authentication.getName(), request);
    return toResponse(payment);
  }

  @GetMapping("/{id}")
  public PaymentResponse get(@PathVariable Long id, Authentication authentication) {
    Payment payment = paymentService.getPayment(id, authentication.getName());
    return toResponse(payment);
  }

  @PostMapping("/auto-debit")
  public AutoDebitResult autoDebit(@Valid @RequestBody AutoDebitRequest request, Authentication authentication) {
    return autoDebitService.process(userService.getByEmail(authentication.getName()), request.getPaymentIds());
  }

  private PaymentResponse toResponse(Payment payment) {
    return new PaymentResponse(
      payment.getId(),
      payment.getProduct().getId(),
      payment.getAmount(),
      payment.getStatus(),
      payment.getMercadoPagoPaymentId(),
      payment.getQrCode(),
      payment.getQrCodeBase64(),
      payment.getPaymentLink(),
      payment.getCreatedAt()
    );
  }
}

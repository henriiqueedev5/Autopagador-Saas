package com.autopagador.controller;

import com.autopagador.dto.PaymentRequest;
import com.autopagador.dto.PaymentResponse;
import com.autopagador.entity.Payment;
import com.autopagador.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
  private final PaymentService paymentService;

  public PaymentController(PaymentService paymentService) {
    this.paymentService = paymentService;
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

  private PaymentResponse toResponse(Payment payment) {
    return new PaymentResponse(
      payment.getId(),
      payment.getProduct().getId(),
      payment.getAmount(),
      payment.getStatus(),
      payment.getMethod(),
      payment.getPixPayload(),
      payment.getPixQrCode(),
      payment.getExternalId(),
      payment.getCreatedAt()
    );
  }
}

package com.autopagador.service;

import com.autopagador.dto.PaymentRequest;
import com.autopagador.entity.AccessGrant;
import com.autopagador.entity.Payment;
import com.autopagador.entity.PaymentMethod;
import com.autopagador.entity.PaymentStatus;
import com.autopagador.entity.Product;
import com.autopagador.entity.User;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.AccessGrantRepository;
import com.autopagador.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
  private final PaymentRepository paymentRepository;
  private final ProductService productService;
  private final UserService userService;
  private final AccessGrantRepository accessGrantRepository;
  private final QrCodeService qrCodeService;

  public PaymentService(PaymentRepository paymentRepository,
                        ProductService productService,
                        UserService userService,
                        AccessGrantRepository accessGrantRepository,
                        QrCodeService qrCodeService) {
    this.paymentRepository = paymentRepository;
    this.productService = productService;
    this.userService = userService;
    this.accessGrantRepository = accessGrantRepository;
    this.qrCodeService = qrCodeService;
  }

  @Transactional
  public Payment createPayment(String userEmail, PaymentRequest request) {
    User user = userService.getByEmail(userEmail);
    Product product = productService.getById(request.getProductId());
    if (!product.isActive()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Produto inativo");
    }
    Payment payment = new Payment();
    payment.setUser(user);
    payment.setProduct(product);
    payment.setAmount(product.getPrice());
    payment.setMethod(request.getMethod());
    payment.setExternalId(UUID.randomUUID().toString());

    if (request.getMethod() == PaymentMethod.PIX) {
      String payload = buildPixPayload(user, product, payment.getExternalId(), product.getPrice());
      payment.setPixPayload(payload);
      payment.setPixQrCode(qrCodeService.generateBase64Png(payload));
    }

    if (request.getMethod() == PaymentMethod.CARD) {
      validateCardData(request);
    }

    return paymentRepository.save(payment);
  }

  public Payment getPayment(Long id, String userEmail) {
    Payment payment = paymentRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cobrança não encontrada"));
    if (!payment.getUser().getEmail().equals(userEmail)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Acesso negado");
    }
    return payment;
  }

  @Transactional
  public Payment updateStatusByWebhook(String externalId, PaymentStatus status) {
    Payment payment = paymentRepository.findByExternalId(externalId)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cobrança não encontrada"));
    if (payment.getStatus() == PaymentStatus.PAGO) {
      return payment;
    }
    payment.setStatus(status);
    payment.setUpdatedAt(Instant.now());
    Payment saved = paymentRepository.save(payment);
    if (status == PaymentStatus.PAGO) {
      grantAccess(saved);
    }
    return saved;
  }

  private void grantAccess(Payment payment) {
    AccessGrant existing = accessGrantRepository
      .findByUserIdAndProductId(payment.getUser().getId(), payment.getProduct().getId())
      .orElse(null);
    if (existing != null) {
      return;
    }
    AccessGrant grant = new AccessGrant();
    grant.setUser(payment.getUser());
    grant.setProduct(payment.getProduct());
    grant.setPayment(payment);
    accessGrantRepository.save(grant);
  }

  private String buildPixPayload(User user, Product product, String externalId, BigDecimal amount) {
    return String.format(
      "PAYLOAD|name=%s|product=%s|amount=%s|externalId=%s",
      user.getName(),
      product.getName(),
      amount.setScale(2),
      externalId
    );
  }

  private void validateCardData(PaymentRequest request) {
    if (request.getCardHolder() == null || request.getCardHolder().isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Titular do cartão obrigatório");
    }
    if (request.getCardNumber() == null || request.getCardNumber().length() < 12) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Número do cartão inválido");
    }
    if (request.getCardExpiry() == null || request.getCardExpiry().length() < 4) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Validade do cartão inválida");
    }
  }
}

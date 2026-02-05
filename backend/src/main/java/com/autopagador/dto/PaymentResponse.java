package com.autopagador.dto;

import com.autopagador.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public class PaymentResponse {
  private Long id;
  private Long productId;
  private BigDecimal amount;
  private PaymentStatus status;
  private String mercadoPagoPaymentId;
  private String qrCode;
  private String qrCodeBase64;
  private String paymentLink;
  private Instant createdAt;

  public PaymentResponse(Long id, Long productId, BigDecimal amount, PaymentStatus status,
                         String mercadoPagoPaymentId, String qrCode, String qrCodeBase64, String paymentLink,
                         Instant createdAt) {
    this.id = id;
    this.productId = productId;
    this.amount = amount;
    this.status = status;
    this.mercadoPagoPaymentId = mercadoPagoPaymentId;
    this.qrCode = qrCode;
    this.qrCodeBase64 = qrCodeBase64;
    this.paymentLink = paymentLink;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public Long getProductId() {
    return productId;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  public String getMercadoPagoPaymentId() {
    return mercadoPagoPaymentId;
  }

  public String getQrCode() {
    return qrCode;
  }

  public String getQrCodeBase64() {
    return qrCodeBase64;
  }

  public String getPaymentLink() {
    return paymentLink;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

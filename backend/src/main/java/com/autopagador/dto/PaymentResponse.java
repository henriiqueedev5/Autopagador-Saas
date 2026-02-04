package com.autopagador.dto;

import com.autopagador.entity.PaymentMethod;
import com.autopagador.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public class PaymentResponse {
  private Long id;
  private Long productId;
  private BigDecimal amount;
  private PaymentStatus status;
  private PaymentMethod method;
  private String pixPayload;
  private String pixQrCode;
  private String externalId;
  private Instant createdAt;

  public PaymentResponse(Long id, Long productId, BigDecimal amount, PaymentStatus status, PaymentMethod method,
                         String pixPayload, String pixQrCode, String externalId, Instant createdAt) {
    this.id = id;
    this.productId = productId;
    this.amount = amount;
    this.status = status;
    this.method = method;
    this.pixPayload = pixPayload;
    this.pixQrCode = pixQrCode;
    this.externalId = externalId;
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

  public PaymentMethod getMethod() {
    return method;
  }

  public String getPixPayload() {
    return pixPayload;
  }

  public String getPixQrCode() {
    return pixQrCode;
  }

  public String getExternalId() {
    return externalId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

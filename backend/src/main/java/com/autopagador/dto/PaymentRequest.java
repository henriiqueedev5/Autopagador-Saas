package com.autopagador.dto;

import com.autopagador.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {
  @NotNull
  private Long productId;

  @NotNull
  private PaymentMethod method;

  private String cardHolder;
  private String cardNumber;
  private String cardExpiry;

  public Long getProductId() {
    return productId;
  }

  public void setProductId(Long productId) {
    this.productId = productId;
  }

  public PaymentMethod getMethod() {
    return method;
  }

  public void setMethod(PaymentMethod method) {
    this.method = method;
  }

  public String getCardHolder() {
    return cardHolder;
  }

  public void setCardHolder(String cardHolder) {
    this.cardHolder = cardHolder;
  }

  public String getCardNumber() {
    return cardNumber;
  }

  public void setCardNumber(String cardNumber) {
    this.cardNumber = cardNumber;
  }

  public String getCardExpiry() {
    return cardExpiry;
  }

  public void setCardExpiry(String cardExpiry) {
    this.cardExpiry = cardExpiry;
  }
}

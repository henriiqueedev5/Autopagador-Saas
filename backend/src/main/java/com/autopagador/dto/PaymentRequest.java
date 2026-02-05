package com.autopagador.dto;

import jakarta.validation.constraints.NotNull;

public class PaymentRequest {
  @NotNull
  private Long productId;

  public Long getProductId() {
    return productId;
  }

  public void setProductId(Long productId) {
    this.productId = productId;
  }
}

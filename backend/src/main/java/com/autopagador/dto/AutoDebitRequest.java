package com.autopagador.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class AutoDebitRequest {
  @NotEmpty
  private List<Long> paymentIds;

  public List<Long> getPaymentIds() {
    return paymentIds;
  }

  public void setPaymentIds(List<Long> paymentIds) {
    this.paymentIds = paymentIds;
  }
}

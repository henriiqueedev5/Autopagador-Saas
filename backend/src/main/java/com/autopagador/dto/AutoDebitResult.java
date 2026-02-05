package com.autopagador.dto;

import java.math.BigDecimal;
import java.util.List;

public class AutoDebitResult {
  private BigDecimal startingBalance;
  private BigDecimal endingBalance;
  private List<Long> approvedPayments;
  private List<Long> skippedPayments;

  public AutoDebitResult(BigDecimal startingBalance, BigDecimal endingBalance,
                         List<Long> approvedPayments, List<Long> skippedPayments) {
    this.startingBalance = startingBalance;
    this.endingBalance = endingBalance;
    this.approvedPayments = approvedPayments;
    this.skippedPayments = skippedPayments;
  }

  public BigDecimal getStartingBalance() {
    return startingBalance;
  }

  public BigDecimal getEndingBalance() {
    return endingBalance;
  }

  public List<Long> getApprovedPayments() {
    return approvedPayments;
  }

  public List<Long> getSkippedPayments() {
    return skippedPayments;
  }
}

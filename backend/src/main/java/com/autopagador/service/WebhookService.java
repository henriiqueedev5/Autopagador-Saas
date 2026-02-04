package com.autopagador.service;

import com.autopagador.dto.WebhookPaymentRequest;
import com.autopagador.entity.Payment;
import com.autopagador.exception.ApiException;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
  private final String secret;
  private final PaymentService paymentService;

  public WebhookService(@Value("${app.webhook.secret}") String secret, PaymentService paymentService) {
    this.secret = secret;
    this.paymentService = paymentService;
  }

  public Payment handlePaymentWebhook(WebhookPaymentRequest request, String signature) {
    if (!isValidSignature(request, signature)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Assinatura inválida");
    }
    return paymentService.updateStatusByWebhook(request.getExternalId(), request.getStatus());
  }

  private boolean isValidSignature(WebhookPaymentRequest request, String signature) {
    String payload = request.getExternalId() + ":" + request.getStatus();
    String expected = hmacSha256(payload);
    return expected.equals(signature);
  }

  private String hmacSha256(String payload) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
      StringBuilder builder = new StringBuilder();
      for (byte b : hash) {
        builder.append(String.format("%02x", b));
      }
      return builder.toString();
    } catch (Exception ex) {
      throw new IllegalStateException("Erro ao validar assinatura", ex);
    }
  }
}

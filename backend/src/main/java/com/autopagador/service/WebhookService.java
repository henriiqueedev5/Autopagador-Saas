package com.autopagador.service;

import com.autopagador.exception.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
  private final String secret;
  private final PaymentService paymentService;
  private final MercadoPagoService mercadoPagoService;
  private final ObjectMapper objectMapper;

  public WebhookService(@Value("${app.mercadopago.webhook-secret}") String secret,
                        PaymentService paymentService,
                        MercadoPagoService mercadoPagoService,
                        ObjectMapper objectMapper) {
    this.secret = secret;
    this.paymentService = paymentService;
    this.mercadoPagoService = mercadoPagoService;
    this.objectMapper = objectMapper;
  }

  public void handleMercadoPagoWebhook(String signature, String requestId, String rawBody) {
    if (!isValidSignature(signature, rawBody)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Assinatura inválida");
    }
    String paymentId = extractPaymentId(rawBody);
    MercadoPagoService.MercadoPagoPayment payment = mercadoPagoService.fetchPayment(paymentId);
    paymentService.updateStatusFromMercadoPago(payment.id(), payment.status());
  }

  private boolean isValidSignature(String signatureHeader, String rawBody) {
    Map<String, String> parsed = SignatureParser.parse(signatureHeader);
    String ts = parsed.get("ts");
    String v1 = parsed.get("v1");
    if (ts == null || v1 == null) {
      return false;
    }
    String payload = ts + "." + rawBody;
    String expected = hmacSha256(payload);
    return expected.equals(v1);
  }

  private String extractPaymentId(String rawBody) {
    try {
      JsonNode root = objectMapper.readTree(rawBody);
      String paymentId = root.path("data").path("id").asText(null);
      if (paymentId == null || paymentId.isBlank()) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Payload inválido");
      }
      return paymentId;
    } catch (Exception ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Payload inválido");
    }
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

  private static class SignatureParser {
    private static Map<String, String> parse(String header) {
      if (header == null) {
        return Map.of();
      }
      String[] parts = header.split(",");
      String ts = null;
      String v1 = null;
      for (String part : parts) {
        String[] kv = part.trim().split("=");
        if (kv.length == 2) {
          if (kv[0].equals("ts")) {
            ts = kv[1];
          }
          if (kv[0].equals("v1")) {
            v1 = kv[1];
          }
        }
      }
      return Map.of(
        "ts", ts == null ? "" : ts,
        "v1", v1 == null ? "" : v1
      );
    }
  }
}

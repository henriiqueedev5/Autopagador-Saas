package com.autopagador.service;

import com.autopagador.entity.PaymentStatus;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.common.RequestOptions;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.payment.PaymentCreateRequest;
import com.mercadopago.client.payment.PaymentPayerRequest;
import com.mercadopago.resources.payment.Payment;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MercadoPagoService {
  private final String accessToken;
  private final String notificationUrl;

  public MercadoPagoService(@Value("${app.mercadopago.access-token}") String accessToken,
                            @Value("${app.mercadopago.notification-url}") String notificationUrl) {
    this.accessToken = accessToken;
    this.notificationUrl = notificationUrl;
    MercadoPagoConfig.setAccessToken(accessToken);
  }

  public MercadoPagoPayment createPixPayment(String payerEmail, BigDecimal amount, String description, String externalReference) {
    PaymentClient client = new PaymentClient();
    PaymentCreateRequest request = PaymentCreateRequest.builder()
      .transactionAmount(amount)
      .description(description)
      .paymentMethodId("pix")
      .notificationUrl(notificationUrl)
      .externalReference(externalReference)
      .payer(PaymentPayerRequest.builder().email(payerEmail).build())
      .build();

    try {
      RequestOptions options = RequestOptions.builder()
        .accessToken(accessToken)
        .idempotencyKey(UUID.randomUUID().toString())
        .build();
      Payment response = client.create(request, options);
      PaymentStatus status = mapStatus(response.getStatus());
      String qrCode = response.getPointOfInteraction().getTransactionData().getQrCode();
      String qrCodeBase64 = response.getPointOfInteraction().getTransactionData().getQrCodeBase64();
      String paymentLink = response.getPointOfInteraction().getTransactionData().getTicketUrl();
      return new MercadoPagoPayment(String.valueOf(response.getId()), status, qrCode, qrCodeBase64, paymentLink);
    } catch (Exception ex) {
      throw new IllegalStateException("Falha ao criar pagamento no Mercado Pago", ex);
    }
  }

  public MercadoPagoPayment fetchPayment(String paymentId) {
    try {
      PaymentClient client = new PaymentClient();
      Payment response = client.get(Long.parseLong(paymentId));
      PaymentStatus status = mapStatus(response.getStatus());
      return new MercadoPagoPayment(String.valueOf(response.getId()), status,
        response.getPointOfInteraction() != null ? response.getPointOfInteraction().getTransactionData().getQrCode() : null,
        response.getPointOfInteraction() != null ? response.getPointOfInteraction().getTransactionData().getQrCodeBase64() : null,
        response.getPointOfInteraction() != null ? response.getPointOfInteraction().getTransactionData().getTicketUrl() : null
      );
    } catch (Exception ex) {
      throw new IllegalStateException("Falha ao consultar pagamento no Mercado Pago", ex);
    }
  }

  private PaymentStatus mapStatus(String status) {
    if (status == null) {
      return PaymentStatus.PENDING;
    }
    return switch (status.toLowerCase()) {
      case "approved" -> PaymentStatus.APPROVED;
      case "rejected" -> PaymentStatus.REJECTED;
      case "cancelled" -> PaymentStatus.CANCELLED;
      default -> PaymentStatus.PENDING;
    };
  }

  public record MercadoPagoPayment(String id, PaymentStatus status, String qrCode, String qrCodeBase64, String paymentLink) {
  }
}

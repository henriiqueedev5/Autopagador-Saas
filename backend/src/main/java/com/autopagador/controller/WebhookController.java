package com.autopagador.controller;

import com.autopagador.dto.WebhookPaymentRequest;
import com.autopagador.service.WebhookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
  private final WebhookService webhookService;

  public WebhookController(WebhookService webhookService) {
    this.webhookService = webhookService;
  }

  @PostMapping("/payments")
  public void handlePayment(@Valid @RequestBody WebhookPaymentRequest request,
                            @RequestHeader("X-Webhook-Signature") String signature) {
    webhookService.handlePaymentWebhook(request, signature);
  }
}

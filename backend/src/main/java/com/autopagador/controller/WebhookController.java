package com.autopagador.controller;

import com.autopagador.service.WebhookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
public class WebhookController {
  private final WebhookService webhookService;

  public WebhookController(WebhookService webhookService) {
    this.webhookService = webhookService;
  }

  @PostMapping("/mercadopago")
  public ResponseEntity<Void> handle(@RequestHeader("x-signature") String signature,
                                     @RequestHeader(value = "x-request-id", required = false) String requestId,
                                     @RequestBody String rawBody) {
    webhookService.handleMercadoPagoWebhook(signature, requestId, rawBody);
    return ResponseEntity.ok().build();
  }
}

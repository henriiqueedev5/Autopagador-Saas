package com.autopagador.service;

import com.autopagador.dto.PaymentRequest;
import com.autopagador.entity.AccessGrant;
import com.autopagador.entity.Order;
import com.autopagador.entity.Payment;
import com.autopagador.entity.PaymentStatus;
import com.autopagador.entity.Product;
import com.autopagador.entity.User;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.AccessGrantRepository;
import com.autopagador.repository.OrderRepository;
import com.autopagador.repository.PaymentRepository;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
  private final PaymentRepository paymentRepository;
  private final ProductService productService;
  private final UserService userService;
  private final AccessGrantRepository accessGrantRepository;
  private final OrderRepository orderRepository;
  private final MercadoPagoService mercadoPagoService;

  public PaymentService(PaymentRepository paymentRepository,
                        ProductService productService,
                        UserService userService,
                        AccessGrantRepository accessGrantRepository,
                        OrderRepository orderRepository,
                        MercadoPagoService mercadoPagoService) {
    this.paymentRepository = paymentRepository;
    this.productService = productService;
    this.userService = userService;
    this.accessGrantRepository = accessGrantRepository;
    this.orderRepository = orderRepository;
    this.mercadoPagoService = mercadoPagoService;
  }

  @Transactional
  public Payment createPayment(String userEmail, PaymentRequest request) {
    User user = userService.getByEmail(userEmail);
    Product product = productService.getById(request.getProductId());
    if (!product.isActive()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Produto inativo");
    }

    Payment payment = new Payment();
    payment.setUser(user);
    payment.setProduct(product);
    payment.setAmount(product.getPrice());
    payment.setStatus(PaymentStatus.PENDING);
    payment = paymentRepository.save(payment);

    Order order = new Order();
    order.setUser(user);
    order.setProduct(product);
    order.setPayment(payment);
    order.setStatus(PaymentStatus.PENDING);
    orderRepository.save(order);

    MercadoPagoService.MercadoPagoPayment mpPayment = mercadoPagoService.createPixPayment(
      user.getEmail(),
      product.getPrice(),
      "Compra de " + product.getName(),
      order.getId().toString()
    );

    payment.setMercadoPagoPaymentId(mpPayment.id());
    payment.setQrCode(mpPayment.qrCode());
    payment.setQrCodeBase64(mpPayment.qrCodeBase64());
    payment.setPaymentLink(mpPayment.paymentLink());
    payment.setStatus(mpPayment.status());
    payment.setUpdatedAt(Instant.now());

    Payment saved = paymentRepository.save(payment);
    order.setStatus(saved.getStatus());
    orderRepository.save(order);

    if (saved.getStatus() == PaymentStatus.APPROVED) {
      grantAccess(saved);
    }

    return saved;
  }

  public Payment getPayment(Long id, String userEmail) {
    Payment payment = paymentRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cobrança não encontrada"));
    if (!payment.getUser().getEmail().equals(userEmail)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Acesso negado");
    }
    return payment;
  }

  @Transactional
  public Payment updateStatusFromMercadoPago(String mercadoPagoPaymentId, PaymentStatus status) {
    Payment payment = paymentRepository.findByMercadoPagoPaymentId(mercadoPagoPaymentId)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cobrança não encontrada"));

    if (payment.getStatus() == PaymentStatus.APPROVED) {
      return payment;
    }

    payment.setStatus(status);
    payment.setUpdatedAt(Instant.now());
    Payment saved = paymentRepository.save(payment);
    Order order = orderRepository.findByPaymentId(saved.getId())
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    order.setStatus(saved.getStatus());
    orderRepository.save(order);

    if (status == PaymentStatus.APPROVED) {
      grantAccess(saved);
    }

    return saved;
  }

  @Transactional
  public Payment approveFromWallet(Payment payment) {
    if (payment.getStatus() == PaymentStatus.APPROVED) {
      return payment;
    }
    payment.setStatus(PaymentStatus.APPROVED);
    payment.setUpdatedAt(Instant.now());
    Payment saved = paymentRepository.save(payment);
    Order order = orderRepository.findByPaymentId(saved.getId())
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    order.setStatus(saved.getStatus());
    orderRepository.save(order);
    grantAccess(saved);
    return saved;
  }

  private void grantAccess(Payment payment) {
    AccessGrant existing = accessGrantRepository
      .findByUserIdAndProductId(payment.getUser().getId(), payment.getProduct().getId())
      .orElse(null);
    if (existing != null) {
      return;
    }
    AccessGrant grant = new AccessGrant();
    grant.setUser(payment.getUser());
    grant.setProduct(payment.getProduct());
    grant.setPayment(payment);
    accessGrantRepository.save(grant);
  }
}

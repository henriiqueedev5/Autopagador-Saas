package com.autopagador.repository;

import com.autopagador.entity.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
  Optional<Payment> findByMercadoPagoPaymentId(String mercadoPagoPaymentId);
}

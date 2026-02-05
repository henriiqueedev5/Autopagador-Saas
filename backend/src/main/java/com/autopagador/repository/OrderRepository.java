package com.autopagador.repository;

import com.autopagador.entity.Order;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
  Optional<Order> findByPaymentId(Long paymentId);
}

package com.autopagador.repository;

import com.autopagador.entity.AccessGrant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessGrantRepository extends JpaRepository<AccessGrant, Long> {
  Optional<AccessGrant> findByUserIdAndProductId(Long userId, Long productId);
}

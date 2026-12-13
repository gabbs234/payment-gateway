package com.ficmart.gateway;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
List<Payment> findByOrderId(String orderId);
List<Payment> findByCustomerIdOrderByCreatedAtDesc(String customerId);
List<Payment> findByStatusAndUpdatedAtBefore(PaymentStatus status,  Instant cutoff);
}

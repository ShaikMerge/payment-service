package org.atlas.paymentservice.repository;

import org.atlas.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<Payment, Long> {

        Optional<Payment> findByOrderId(Long orderId);
}

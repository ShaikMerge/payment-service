package org.atlas.paymentservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.atlas.paymentservice.dto.OrderEvent;
import org.atlas.paymentservice.entity.Payment;
import org.atlas.paymentservice.repository.PaymentJpaRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentJpaRepository paymentJpaRepository;

    public void processPayment(OrderEvent orderEvent) {
        Payment payment = Payment.builder()
                .orderId(orderEvent.getOrderId())
                .customerId(orderEvent.getCustomerId())
                .amount(orderEvent.getAmount())
                .status("PROCESSING")
                .build();
        paymentJpaRepository.save(payment);
        try{
            //TODO: Integrate with actual payment gateway here
            Thread.sleep(5000); // Simulate payment processing delay
            payment.setStatus("COMPLETED");
            payment.setTransactionId(UUID.randomUUID().toString());
            paymentJpaRepository.save(payment);
            log.info("Payment completed for order: {}", orderEvent.getOrderId());
        } catch (InterruptedException e) {
            payment.setStatus("FAILED");
            paymentJpaRepository.save(payment);
            log.info("Payment processing failed for order: {}", orderEvent.getOrderId());
            Thread.currentThread().interrupt();
        }
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentJpaRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}

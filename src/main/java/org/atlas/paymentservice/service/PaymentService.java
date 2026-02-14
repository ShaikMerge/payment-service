package org.atlas.paymentservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.atlas.paymentservice.dto.OrderEvent;
import org.atlas.paymentservice.dto.PaymentEvent;
import org.atlas.paymentservice.entity.Payment;
import org.atlas.paymentservice.repository.PaymentJpaRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentJpaRepository paymentJpaRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public void processPayment(OrderEvent orderEvent) {
        Payment payment = Payment.builder()
                .orderId(orderEvent.getOrderId())
                .customerId(orderEvent.getCustomerId())
                .amount(orderEvent.getAmount())
                .status("PROCESSING")
                .build();
        paymentJpaRepository.save(payment);

        try{

            Thread.sleep(5000); // Simulate payment processing delay
            payment.setStatus("COMPLETED");
            payment.setTransactionId(UUID.randomUUID().toString());
            paymentJpaRepository.save(payment);
            log.info("Payment completed for order: {}", orderEvent.getOrderId());
            try {
                publishPaymentEvent(payment, "PAYMENT_COMPLETED");
            } catch (Exception ex) {
                log.error("Failed to publish payment event", ex);
            }
            log.info("Payment Published to topic payment-events ");
        } catch (InterruptedException e) {
            payment.setStatus("FAILED");
            paymentJpaRepository.save(payment);
            log.info("Payment processing failed for order: {}", orderEvent.getOrderId());
            publishPaymentEvent(payment, "PAYMENT_FAILED");
            Thread.currentThread().interrupt();

        }

    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentJpaRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public void publishPaymentEvent(Payment payment, String eventType) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .customerId(payment.getCustomerId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .timestamp(LocalDateTime.now().toString())
                .eventType(eventType)
                .build();

        kafkaTemplate.send("payment-events", event);

    }


}

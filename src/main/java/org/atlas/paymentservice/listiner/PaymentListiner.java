package org.atlas.paymentservice.listiner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.atlas.paymentservice.dto.OrderEvent;
import org.atlas.paymentservice.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class PaymentListiner {


    private final PaymentService paymentService;

    @KafkaListener(topics = "order-events")
    public void processOrderEvent(OrderEvent orderEvent) {
        log.info("Received order event: {}", orderEvent);
        paymentService.processPayment(orderEvent);

    }


}

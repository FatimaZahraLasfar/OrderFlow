package org.fzl.orderservice.publisher;
import org.axonframework.eventhandling.EventHandler;
import org.fzl.orderservice.events.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {
    private final KafkaTemplate<String, Object> kafka;
    public OrderEventPublisher(KafkaTemplate<String, Object> k) { this.kafka = k; }

    @EventHandler public void on(OrderCreatedEvent e) { kafka.send("order-events", e.id(), e); }
    @EventHandler public void on(OrderActivatedEvent e) { kafka.send("order-events", e.id(), e); }
    @EventHandler public void on(OrderCancelledEvent e) { kafka.send("order-events", e.id(), e); }
    @EventHandler public void on(OrderPreparedEvent e) { kafka.send("order-events", e.id(), e); }
    @EventHandler public void on(OrderShippedEvent e) { kafka.send("order-events", e.id(), e); }
    @EventHandler public void on(OrderDeliveredEvent e) { kafka.send("order-events", e.id(), e); }
}

package org.fzl.customerservice.publisher;
import org.axonframework.eventhandling.EventHandler;
import org.fzl.customerservice.events.CustomerCreatedEvent;
import org.fzl.customerservice.events.CustomerDeletedEvent;
import org.fzl.customerservice.events.CustomerUpdatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventPublisher {
    private final KafkaTemplate<String, Object> kafka;
    public CustomerEventPublisher(KafkaTemplate<String, Object> kafka) { this.kafka = kafka; }

    @EventHandler
    public void on(CustomerCreatedEvent e) { kafka.send("customer-events", e.id(), e); }
    @EventHandler
    public void on(CustomerUpdatedEvent e) { kafka.send("customer-events", e.id(), e); }
    @EventHandler
    public void on(CustomerDeletedEvent e) { kafka.send("customer-events", e.id(), e); }
}
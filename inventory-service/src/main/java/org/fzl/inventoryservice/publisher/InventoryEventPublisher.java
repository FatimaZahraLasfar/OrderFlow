package org.fzl.inventoryservice.publisher;
import org.axonframework.eventhandling.EventHandler;
import org.fzl.inventoryservice.events.ProductCreatedEvent;
import org.fzl.inventoryservice.events.ProductUpdatedEvent;
import org.fzl.inventoryservice.events.StockReleasedEvent;
import org.fzl.inventoryservice.events.StockReservedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventPublisher {
    private final KafkaTemplate<String, Object> kafka;
    public InventoryEventPublisher(KafkaTemplate<String, Object> k) { this.kafka = k; }

    @EventHandler public void on(ProductCreatedEvent e) { kafka.send("inventory-events", e.id(), e); }
    @EventHandler public void on(ProductUpdatedEvent e) { kafka.send("inventory-events", e.id(), e); }
    @EventHandler public void on(StockReservedEvent e) { kafka.send("inventory-events", e.productId(), e); }
    @EventHandler public void on(StockReleasedEvent e) { kafka.send("inventory-events", e.productId(), e); }
}
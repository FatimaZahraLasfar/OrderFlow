package org.fzl.orderservice.projection;

import org.axonframework.eventhandling.EventHandler;
import org.fzl.orderservice.domain.OrderEntity;
import org.fzl.orderservice.domain.OrderLineEntity;
import org.fzl.orderservice.domain.OrderStatus;
import org.fzl.orderservice.events.*;
import org.fzl.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Component
public class OrderProjection {
    private final OrderRepository repo;
    public OrderProjection(OrderRepository r) { this.repo = r; }

    @EventHandler @Transactional
    public void on(OrderCreatedEvent e) {
        OrderEntity o = new OrderEntity();
        o.setId(e.id()); o.setCustomerId(e.customerId()); o.setOrderDate(e.orderDate());
        o.setDeliveryDate(e.deliveryDate()); o.setDeliveryAddress(e.deliveryAddress());
        o.setStatus(OrderStatus.CREATED); o.setTotalAmount(e.totalAmount());

        for (OrderCreatedEvent.Line l : e.lines()) {
            OrderLineEntity le = new OrderLineEntity();
            le.setId(UUID.randomUUID().toString()); le.setProductId(l.productId());
            le.setQuantity(l.quantity()); le.setUnitPrice(l.unitPrice()); le.setDiscount(l.discount());
            o.getLines().add(le);
        }
        repo.save(o);
    }

    private void update(String id, OrderStatus status) {
        repo.findById(id).ifPresent(o -> { o.setStatus(status); repo.save(o); });
    }
    @EventHandler @Transactional public void on(OrderActivatedEvent e) { update(e.id(), OrderStatus.ACTIVATED); }
    @EventHandler @Transactional public void on(OrderCancelledEvent e) { update(e.id(), OrderStatus.CANCELLED); }
    @EventHandler @Transactional public void on(OrderPreparedEvent e) { update(e.id(), OrderStatus.PREPARING); }
    @EventHandler @Transactional public void on(OrderShippedEvent e) { update(e.id(), OrderStatus.SHIPPED); }
    @EventHandler @Transactional public void on(OrderDeliveredEvent e) { update(e.id(), OrderStatus.DELIVERED); }
}
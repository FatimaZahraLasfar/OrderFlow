package org.fzl.orderservice.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.fzl.orderservice.commands.*;
import org.fzl.orderservice.domain.OrderStatus;
import org.fzl.orderservice.events.*;
import java.math.BigDecimal;
import java.util.List;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier private String id;
    private OrderStatus status;

    public OrderAggregate() {}

    @CommandHandler
    public OrderAggregate(CreateOrderCommand cmd) {
        if (cmd.lines() == null || cmd.lines().isEmpty()) throw new IllegalArgumentException("Order must have lines");

        BigDecimal total = cmd.lines().stream()
                .map(l -> l.unitPrice().multiply(BigDecimal.valueOf(l.quantity()))
                        .subtract(l.discount() == null ? BigDecimal.ZERO : l.discount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<OrderCreatedEvent.Line> lines = cmd.lines().stream()
                .map(l -> new OrderCreatedEvent.Line(l.productId(), l.quantity(), l.unitPrice(), l.discount()))
                .toList();

        AggregateLifecycle.apply(new OrderCreatedEvent(cmd.id(), cmd.customerId(), cmd.orderDate(),
                cmd.deliveryDate(), cmd.deliveryAddress(), lines, total));
    }

    @CommandHandler public void handle(ActivateOrderCommand c) {
        if (status != OrderStatus.CREATED) throw new IllegalStateException("Only CREATED can be activated");
        AggregateLifecycle.apply(new OrderActivatedEvent(id));
    }
    @CommandHandler public void handle(CancelOrderCommand c) {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) throw new IllegalStateException("Cannot cancel shipped/delivered");
        AggregateLifecycle.apply(new OrderCancelledEvent(id));
    }
    @CommandHandler public void handle(PrepareOrderCommand c) {
        if (status != OrderStatus.ACTIVATED) throw new IllegalStateException("Only ACTIVATED can be prepared");
        AggregateLifecycle.apply(new OrderPreparedEvent(id));
    }
    @CommandHandler public void handle(ShipOrderCommand c) {
        if (status != OrderStatus.PREPARING) throw new IllegalStateException("Only PREPARING can be shipped");
        AggregateLifecycle.apply(new OrderShippedEvent(id));
    }
    @CommandHandler public void handle(DeliverOrderCommand c) {
        if (status != OrderStatus.SHIPPED) throw new IllegalStateException("Only SHIPPED can be delivered");
        AggregateLifecycle.apply(new OrderDeliveredEvent(id));
    }

    @EventSourcingHandler public void on(OrderCreatedEvent e) { this.id = e.id(); this.status = OrderStatus.CREATED; }
    @EventSourcingHandler public void on(OrderActivatedEvent e) { this.status = OrderStatus.ACTIVATED; }
    @EventSourcingHandler public void on(OrderCancelledEvent e) { this.status = OrderStatus.CANCELLED; }
    @EventSourcingHandler public void on(OrderPreparedEvent e) { this.status = OrderStatus.PREPARING; }
    @EventSourcingHandler public void on(OrderShippedEvent e) { this.status = OrderStatus.SHIPPED; }
    @EventSourcingHandler public void on(OrderDeliveredEvent e) { this.status = OrderStatus.DELIVERED; }
}
package org.fzl.inventoryservice.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.fzl.inventoryservice.commands.CreateProductCommand;
import org.fzl.inventoryservice.commands.ReleaseStockCommand;
import org.fzl.inventoryservice.commands.ReserveStockCommand;
import org.fzl.inventoryservice.commands.UpdateProductCommand;
import org.fzl.inventoryservice.domain.ProductStatus;
import org.fzl.inventoryservice.events.ProductCreatedEvent;
import org.fzl.inventoryservice.events.ProductUpdatedEvent;
import org.fzl.inventoryservice.events.StockReleasedEvent;
import org.fzl.inventoryservice.events.StockReservedEvent;

import java.math.BigDecimal;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier private String id;
    private int stockQuantity;
    private ProductStatus status;

    public ProductAggregate() {}

    @CommandHandler
    public ProductAggregate(CreateProductCommand cmd) {
        if (cmd.price() == null || cmd.price().signum() < 0) throw new IllegalArgumentException("Price must be non-negative");
        if (cmd.stockQuantity() < 0) throw new IllegalArgumentException("Stock must be non-negative");
        String status = cmd.stockQuantity() > 0 ? ProductStatus.AVAILABLE.name() : ProductStatus.OUT_OF_STOCK.name();
        AggregateLifecycle.apply(new ProductCreatedEvent(cmd.id(), cmd.name(), cmd.price(), cmd.stockQuantity(), status, cmd.categoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductCommand cmd) {
        String status = cmd.stockQuantity() > 0 ? ProductStatus.AVAILABLE.name() : ProductStatus.OUT_OF_STOCK.name();
        AggregateLifecycle.apply(new ProductUpdatedEvent(cmd.id(), cmd.name(), cmd.price(), cmd.stockQuantity(), status, cmd.categoryId()));
    }

    @CommandHandler
    public void handle(ReserveStockCommand cmd) {
        if (status == ProductStatus.DISCONTINUED) throw new IllegalStateException("Product discontinued");
        if (stockQuantity < cmd.quantity()) throw new IllegalStateException("Insufficient stock");
        AggregateLifecycle.apply(new StockReservedEvent(cmd.productId(), cmd.quantity()));
    }

    @CommandHandler
    public void handle(ReleaseStockCommand cmd) {
        AggregateLifecycle.apply(new StockReleasedEvent(cmd.productId(), cmd.quantity()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent e) {
        this.id = e.id(); this.stockQuantity = e.stockQuantity(); this.status = ProductStatus.valueOf(e.status());
    }
    @EventSourcingHandler
    public void on(ProductUpdatedEvent e) {
        this.stockQuantity = e.stockQuantity(); this.status = ProductStatus.valueOf(e.status());
    }
    @EventSourcingHandler
    public void on(StockReservedEvent e) {
        this.stockQuantity -= e.quantity();
        this.status = stockQuantity > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK;
    }
    @EventSourcingHandler
    public void on(StockReleasedEvent e) {
        this.stockQuantity += e.quantity();
        this.status = stockQuantity > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK;
    }
}
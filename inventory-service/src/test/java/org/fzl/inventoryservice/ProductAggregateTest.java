package org.fzl.inventoryservice;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.fzl.inventoryservice.aggregate.ProductAggregate;
import org.fzl.inventoryservice.commands.CreateProductCommand;
import org.fzl.inventoryservice.commands.ReserveStockCommand;
import org.fzl.inventoryservice.events.ProductCreatedEvent;
import org.fzl.inventoryservice.events.StockReservedEvent;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;

class ProductAggregateTest {
    private AggregateTestFixture<ProductAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(ProductAggregate.class); }

    @Test
    void createProductEmitsEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand("p1", "Laptop", new BigDecimal("1000"), 10, "cat1"))
                .expectEvents(new ProductCreatedEvent("p1", "Laptop", new BigDecimal("1000"), 10, "AVAILABLE", "cat1"));
    }

    @Test
    void reserveStockReducesQuantity() {
        fixture.given(new ProductCreatedEvent("p1", "Laptop", new BigDecimal("1000"), 10, "AVAILABLE", "cat1"))
                .when(new ReserveStockCommand("p1", 3))
                .expectEvents(new StockReservedEvent("p1", 3));
    }

    @Test
    void reserveMoreThanStockFails() {
        fixture.given(new ProductCreatedEvent("p1", "Laptop", new BigDecimal("1000"), 10, "AVAILABLE", "cat1"))
                .when(new ReserveStockCommand("p1", 15))
                .expectException(IllegalStateException.class);
    }
}
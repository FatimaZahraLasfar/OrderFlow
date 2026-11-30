package org.fzl.orderservice;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.fzl.orderservice.aggregate.OrderAggregate;
import org.fzl.orderservice.commands.*;
import org.fzl.orderservice.events.*;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

class OrderAggregateTest {
    private AggregateTestFixture<OrderAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(OrderAggregate.class);
    }

    @Test
    void createOrderComputesTotalCorrectly() {
        // 1. Input for the command
        var lines = List.of(new OrderLineDTO("p1", 2, new BigDecimal("10.00"), BigDecimal.ZERO));

        // 2. Build the EXACT expected event
        var expectedLines = List.of(
                new OrderCreatedEvent.Line("p1", 2, new BigDecimal("10.00"), BigDecimal.ZERO)
        );
        var expectedEvent = new OrderCreatedEvent(
                "o1", "c1", LocalDate.now(), null, "A", expectedLines, new BigDecimal("20.00")
        );

        // 3. Assert using the expected event directly
        fixture.givenNoPriorActivity()
                .when(new CreateOrderCommand("o1", "c1", LocalDate.now(), null, "A", lines))
                .expectEvents(expectedEvent);
    }

    @Test
    void cannotShipFromCreatedState() {
        fixture.given(new OrderCreatedEvent("o1","c1",LocalDate.now(),null,"A", List.of(), BigDecimal.ZERO))
                .when(new ShipOrderCommand("o1"))
                .expectException(IllegalStateException.class);
    }
}
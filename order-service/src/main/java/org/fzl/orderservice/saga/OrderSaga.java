package org.fzl.orderservice.saga;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.fzl.orderservice.events.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import org.fzl.orderflow.inventory.commands.ReserveStockCommand; // ADDED
import org.fzl.orderflow.inventory.commands.ReleaseStockCommand;
@Saga
public class OrderSaga {
    @Autowired private transient CommandGateway commandGateway;

    private List<OrderCreatedEvent.Line> lines;

    @StartSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(OrderCreatedEvent event) {
        this.lines = event.lines();
    }

    @SagaEventHandler(associationProperty = "id")
    public void on(OrderActivatedEvent event) {
        // Send commands to inventory-service to reserve stock
        if (lines != null) {
            lines.forEach(line ->
                    commandGateway.send(new ReserveStockCommand(line.productId(), line.quantity()))
            );
        }
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(OrderCancelledEvent event) {
        if (lines != null) {
            lines.forEach(line ->
                    commandGateway.send(new ReleaseStockCommand(line.productId(), line.quantity()))
            );
        }
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(OrderDeliveredEvent event) { }
}
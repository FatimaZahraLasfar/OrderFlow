package org.fzl.inventoryservice.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.fzl.inventoryservice.commands.CreateCategoryCommand;
import org.fzl.inventoryservice.events.CategoryCreatedEvent;

@Aggregate
public class CategoryAggregate {
    @AggregateIdentifier private String id;
    public CategoryAggregate() {}

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand cmd) {
        AggregateLifecycle.apply(new CategoryCreatedEvent(cmd.id(), cmd.name(), cmd.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent e) { this.id = e.id(); }
}
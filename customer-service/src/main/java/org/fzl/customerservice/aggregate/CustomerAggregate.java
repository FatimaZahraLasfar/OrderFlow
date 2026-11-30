package org.fzl.customerservice.aggregate;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.fzl.customerservice.commands.CreateCustomerCommand;
import org.fzl.customerservice.commands.DeleteCustomerCommand;
import org.fzl.customerservice.commands.UpdateCustomerCommand;
import org.fzl.customerservice.events.CustomerCreatedEvent;
import org.fzl.customerservice.events.CustomerDeletedEvent;
import org.fzl.customerservice.events.CustomerUpdatedEvent;


@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier private String id;
    private String name;
    private String address;
    private String email;
    private String phone;
    private boolean deleted;

    public CustomerAggregate() {}

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand cmd) {
        if (cmd.name() == null || cmd.name().isBlank())
            throw new IllegalArgumentException("Customer name required");
        AggregateLifecycle.apply(new CustomerCreatedEvent(cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand cmd) {
        if (deleted) throw new IllegalStateException("Customer deleted");
        AggregateLifecycle.apply(new CustomerUpdatedEvent(cmd.id(), cmd.name(), cmd.address(), cmd.email(), cmd.phone()));
    }

    @CommandHandler
    public void handle(DeleteCustomerCommand cmd) {
        AggregateLifecycle.apply(new CustomerDeletedEvent(cmd.id()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent e) {
        this.id = e.id(); this.name = e.name(); this.address = e.address();
        this.email = e.email(); this.phone = e.phone(); this.deleted = false;
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent e) {
        this.name = e.name(); this.address = e.address(); this.email = e.email(); this.phone = e.phone();
    }

    @EventSourcingHandler
    public void on(CustomerDeletedEvent e) {
        this.id = e.id(); this.deleted = true;
    }
}
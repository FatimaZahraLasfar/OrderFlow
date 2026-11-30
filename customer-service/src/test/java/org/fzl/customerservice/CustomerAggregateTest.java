package org.fzl.customerservice;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.fzl.customerservice.aggregate.CustomerAggregate;
import org.fzl.customerservice.commands.CreateCustomerCommand;
import org.fzl.customerservice.commands.UpdateCustomerCommand;
import org.fzl.customerservice.events.CustomerCreatedEvent;
import org.fzl.customerservice.events.CustomerUpdatedEvent;
import org.junit.jupiter.api.*;

class CustomerAggregateTest {
    private AggregateTestFixture<CustomerAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(CustomerAggregate.class); }

    @Test
    void createCustomerEmitsEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("c1","Alice","Addr","alice@x.com","123"))
                .expectEvents(new CustomerCreatedEvent("c1","Alice","Addr","alice@x.com","123"));
    }

    @Test
    void updateAfterCreateEmitsUpdate() {
        fixture.given(new CustomerCreatedEvent("c1","Alice","A","alice@x.com","1"))
                .when(new UpdateCustomerCommand("c1","Bob","B","bob@x.com","2"))
                .expectEvents(new CustomerUpdatedEvent("c1","Bob","B","bob@x.com","2"));
    }

    @Test
    void createWithoutNameFails() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand("c1","","A","a@x.com","1"))
                .expectException(IllegalArgumentException.class);
    }
}
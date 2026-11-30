package org.fzl.customerservice.projection;
import org.axonframework.eventhandling.EventHandler;
import org.fzl.customerservice.domain.Customer;
import org.fzl.customerservice.events.CustomerCreatedEvent;
import org.fzl.customerservice.events.CustomerDeletedEvent;
import org.fzl.customerservice.events.CustomerUpdatedEvent;
import org.fzl.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CustomerProjection {
    private final CustomerRepository repository;
    public CustomerProjection(CustomerRepository repository) { this.repository = repository; }

    @EventHandler @Transactional
    public void on(CustomerCreatedEvent e) {
        repository.save(new Customer(e.id(), e.name(), e.address(), e.email(), e.phone()));
    }

    @EventHandler @Transactional
    public void on(CustomerUpdatedEvent e) {
        repository.findById(e.id()).ifPresent(c -> {
            c.setName(e.name()); c.setAddress(e.address()); c.setEmail(e.email()); c.setPhone(e.phone());
            repository.save(c);
        });
    }

    @EventHandler @Transactional
    public void on(CustomerDeletedEvent e) {
        repository.deleteById(e.id());
    }
}
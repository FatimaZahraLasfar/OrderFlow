package org.fzl.customerservice.controller;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.fzl.customerservice.commands.CreateCustomerCommand;
import org.fzl.customerservice.commands.DeleteCustomerCommand;
import org.fzl.customerservice.commands.UpdateCustomerCommand;
import org.fzl.customerservice.dto.CustomerRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/customers")
public class CustomerCommandController {
    private final CommandGateway gateway;
    public CustomerCommandController(CommandGateway gateway) { this.gateway = gateway; }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody CustomerRequest req) {
        String id = UUID.randomUUID().toString();
        return gateway.send(new CreateCustomerCommand(id, req.name(), req.address(), req.email(), req.phone()))
                .thenApply(r -> ResponseEntity.ok(id));
    }

    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public CompletableFuture<ResponseEntity<Void>> update(@PathVariable String id, @RequestBody CustomerRequest req) {
        return gateway.send(new UpdateCustomerCommand(id, req.name(), req.address(), req.email(), req.phone()))
                .thenApply(r -> ResponseEntity.ok().build());
    }

    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public CompletableFuture<ResponseEntity<Void>> delete(@PathVariable String id) {
        return gateway.send(new DeleteCustomerCommand(id))
                .thenApply(r -> ResponseEntity.noContent().build());
    }
}
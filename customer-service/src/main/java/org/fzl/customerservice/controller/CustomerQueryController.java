package org.fzl.customerservice.controller;

import org.fzl.customerservice.dto.CustomerDTO;
import org.fzl.customerservice.repository.CustomerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerQueryController {
    private final CustomerRepository repo;
    public CustomerQueryController(CustomerRepository repo) { this.repo = repo; }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER','ORDER_MANAGER')")
    public List<CustomerDTO> findAll() {
        return repo.findAll().stream()
                .map(c -> new CustomerDTO(c.getId(), c.getName(), c.getAddress(), c.getEmail(), c.getPhone()))
                .toList();
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER','ORDER_MANAGER')")
    public ResponseEntity<CustomerDTO> findOne(@PathVariable String id) {
        return repo.findById(id)
                .map(c -> ResponseEntity.ok(new CustomerDTO(c.getId(), c.getName(), c.getAddress(), c.getEmail(), c.getPhone())))
                .orElse(ResponseEntity.notFound().build());
    }
}
package org.fzl.inventoryservice.controller;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.fzl.inventoryservice.commands.CreateProductCommand;
import org.fzl.inventoryservice.commands.UpdateProductCommand;
import org.fzl.inventoryservice.dto.ProductDTO;
import org.fzl.inventoryservice.dto.ProductRequest;
import org.fzl.inventoryservice.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final CommandGateway gateway;
    private final ProductRepository repo;
    public ProductController(CommandGateway g, ProductRepository r) { this.gateway=g; this.repo=r; }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody ProductRequest req) {
        String id = UUID.randomUUID().toString();
        return gateway.send(new CreateProductCommand(id, req.name(), req.price(), req.stockQuantity(), req.categoryId()))
                .thenApply(r -> ResponseEntity.ok(id));
    }

    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> update(@PathVariable String id, @RequestBody ProductRequest req) {
        return gateway.send(new UpdateProductCommand(id, req.name(), req.price(), req.stockQuantity(), req.categoryId()))
                .thenApply(r -> ResponseEntity.ok().build());
    }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','ORDER_MANAGER')")
    public List<ProductDTO> all() {
        return repo.findAll().stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getPrice(), p.getStockQuantity(), p.getStatus().name(), p.getCategoryId()))
                .toList();
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','ORDER_MANAGER')")
    public ResponseEntity<ProductDTO> one(@PathVariable String id) {
        return repo.findById(id)
                .map(p -> ResponseEntity.ok(new ProductDTO(p.getId(), p.getName(), p.getPrice(), p.getStockQuantity(), p.getStatus().name(), p.getCategoryId())))
                .orElse(ResponseEntity.notFound().build());
    }
}
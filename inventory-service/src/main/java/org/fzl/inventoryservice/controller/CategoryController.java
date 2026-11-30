package org.fzl.inventoryservice.controller;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.fzl.inventoryservice.commands.CreateCategoryCommand;
import org.fzl.inventoryservice.dto.CategoryDTO;
import org.fzl.inventoryservice.dto.CategoryRequest;
import org.fzl.inventoryservice.repository.CategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CommandGateway gateway;
    private final CategoryRepository repo;
    public CategoryController(CommandGateway g, CategoryRepository r) { this.gateway=g; this.repo=r; }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody CategoryRequest req) {
        String id = UUID.randomUUID().toString();
        return gateway.send(new CreateCategoryCommand(id, req.name(), req.description())).thenApply(r -> ResponseEntity.ok(id));
    }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','ORDER_MANAGER')")
    public List<CategoryDTO> all() {
        return repo.findAll().stream().map(c -> new CategoryDTO(c.getId(), c.getName(), c.getDescription())).toList();
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','ORDER_MANAGER')")
    public ResponseEntity<CategoryDTO> one(@PathVariable String id) {
        return repo.findById(id).map(c -> ResponseEntity.ok(new CategoryDTO(c.getId(), c.getName(), c.getDescription()))).orElse(ResponseEntity.notFound().build());
    }
}
package org.fzl.orderservice.controller;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.fzl.orderservice.commands.*;
import org.fzl.orderservice.dto.CreateOrderRequest;
import org.fzl.orderservice.dto.OrderDTO;
import org.fzl.orderservice.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final CommandGateway gateway;
    private final OrderRepository repo;

    public OrderController(CommandGateway g, OrderRepository r) { this.gateway = g; this.repo = r; }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER','CUSTOMER')")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody CreateOrderRequest req) {
        String id = UUID.randomUUID().toString();
        List<OrderLineDTO> lines = req.lines().stream()
                .map(l -> new OrderLineDTO(l.productId(), l.quantity(), l.unitPrice(), l.discount())).toList();

        return gateway.send(new CreateOrderCommand(id, req.customerId(), req.orderDate(),
                req.deliveryDate(), req.deliveryAddress(), lines)).thenApply(r -> ResponseEntity.ok(id));
    }

    @PostMapping("/{id}/activate") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> activate(@PathVariable String id) {
        return gateway.send(new ActivateOrderCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PostMapping("/{id}/cancel") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> cancel(@PathVariable String id) {
        return gateway.send(new CancelOrderCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PostMapping("/{id}/prepare") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> prepare(@PathVariable String id) {
        return gateway.send(new PrepareOrderCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PostMapping("/{id}/ship") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> ship(@PathVariable String id) {
        return gateway.send(new ShipOrderCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @PostMapping("/{id}/deliver") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public CompletableFuture<ResponseEntity<Void>> deliver(@PathVariable String id) {
        return gateway.send(new DeliverOrderCommand(id)).thenApply(r -> ResponseEntity.ok().build());
    }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER','CUSTOMER')")
    public List<OrderDTO> all() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER','CUSTOMER')")
    public ResponseEntity<OrderDTO> one(@PathVariable String id) {
        return repo.findById(id).map(o -> ResponseEntity.ok(toDto(o))).orElse(ResponseEntity.notFound().build());
    }

    private OrderDTO toDto(org.fzl.orderservice.domain.OrderEntity o) {
        return new OrderDTO(o.getId(), o.getCustomerId(), o.getOrderDate(), o.getDeliveryDate(),
                o.getDeliveryAddress(), o.getStatus().name(), o.getTotalAmount(),
                o.getLines().stream().map(l -> new OrderDTO.LineDTO(l.getId(), l.getProductId(),
                        l.getQuantity(), l.getUnitPrice(), l.getDiscount())).toList());
    }
}
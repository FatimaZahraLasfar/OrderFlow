package org.fzl.inventoryservice.projection;
import org.axonframework.eventhandling.EventHandler;
import org.fzl.inventoryservice.domain.Category;
import org.fzl.inventoryservice.domain.Product;
import org.fzl.inventoryservice.domain.ProductStatus;
import org.fzl.inventoryservice.events.*;
import org.fzl.inventoryservice.repository.CategoryRepository;
import org.fzl.inventoryservice.repository.ProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InventoryProjection {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryProjection(CategoryRepository c, ProductRepository p) { this.categories=c; this.products=p; }

    @EventHandler @Transactional
    public void on(CategoryCreatedEvent e) {
        categories.save(new Category(e.id(), e.name(), e.description()));
    }

    @EventHandler @Transactional
    public void on(ProductCreatedEvent e) {
        products.save(new Product(e.id(), e.name(), e.price(), e.stockQuantity(), ProductStatus.valueOf(e.status()), e.categoryId()));
    }

    @EventHandler @Transactional
    public void on(ProductUpdatedEvent e) {
        products.findById(e.id()).ifPresent(p -> {
            p.setName(e.name()); p.setPrice(e.price()); p.setStockQuantity(e.stockQuantity());
            p.setStatus(ProductStatus.valueOf(e.status())); p.setCategoryId(e.categoryId());
            products.save(p);
        });
    }

    @EventHandler @Transactional
    public void on(StockReservedEvent e) {
        products.findById(e.productId()).ifPresent(p -> {
            p.setStockQuantity(p.getStockQuantity() - e.quantity());
            p.setStatus(p.getStockQuantity() > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK);
            products.save(p);
        });
    }

    @EventHandler @Transactional
    public void on(StockReleasedEvent e) {
        products.findById(e.productId()).ifPresent(p -> {
            p.setStockQuantity(p.getStockQuantity() + e.quantity());
            p.setStatus(p.getStockQuantity() > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK);
            products.save(p);
        });
    }
}
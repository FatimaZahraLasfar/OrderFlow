package org.fzl.inventoryservice.events;

import java.math.BigDecimal;

public record ProductCreatedEvent(String id, String name, BigDecimal price, int stockQuantity, String status, String categoryId) {}

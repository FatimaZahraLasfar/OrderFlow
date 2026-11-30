package org.fzl.inventoryservice.dto;

import java.math.BigDecimal;

public record ProductDTO(String id, String name, BigDecimal price, int stockQuantity, String status, String categoryId) {}

package org.fzl.inventoryservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreateProductCommand(@TargetAggregateIdentifier String id, String name, BigDecimal price, int stockQuantity, String categoryId) {}

package org.fzl.orderflow.inventory.commands;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ReserveStockCommand(@TargetAggregateIdentifier String productId, int quantity) {}
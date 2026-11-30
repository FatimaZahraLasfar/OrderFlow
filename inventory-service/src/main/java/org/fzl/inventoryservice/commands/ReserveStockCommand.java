package org.fzl.inventoryservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ReserveStockCommand(@TargetAggregateIdentifier String productId, int quantity) {}

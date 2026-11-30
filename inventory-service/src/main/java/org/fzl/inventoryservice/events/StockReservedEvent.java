package org.fzl.inventoryservice.events;

public record StockReservedEvent(String productId, int quantity) {}

package org.fzl.inventoryservice.events;

public record StockReleasedEvent(String productId, int quantity) {}
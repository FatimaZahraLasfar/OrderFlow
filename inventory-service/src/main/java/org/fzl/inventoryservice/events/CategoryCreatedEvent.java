package org.fzl.inventoryservice.events;

public record CategoryCreatedEvent(String id, String name, String description) {}

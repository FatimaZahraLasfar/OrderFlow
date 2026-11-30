package org.fzl.customerservice.events;

public record CustomerUpdatedEvent(String id, String name, String address, String email, String phone) {}

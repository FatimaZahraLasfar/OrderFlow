package org.fzl.orderservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record PrepareOrderCommand(@TargetAggregateIdentifier String id) {}

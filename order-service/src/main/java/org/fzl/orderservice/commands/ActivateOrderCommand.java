package org.fzl.orderservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ActivateOrderCommand(@TargetAggregateIdentifier String id) {}


package org.fzl.customerservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteCustomerCommand(@TargetAggregateIdentifier String id) {}
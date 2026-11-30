package org.fzl.orderservice.commands;

import java.math.BigDecimal;

public record OrderLineDTO(String productId, int quantity, BigDecimal unitPrice, BigDecimal discount) {}

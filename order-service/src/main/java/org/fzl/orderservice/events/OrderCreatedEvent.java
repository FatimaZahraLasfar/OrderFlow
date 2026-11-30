package org.fzl.orderservice.events;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderCreatedEvent(String id, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                                String deliveryAddress, List<Line> lines, BigDecimal totalAmount) {
    public record Line(String productId, int quantity, BigDecimal unitPrice, BigDecimal discount) {}
}
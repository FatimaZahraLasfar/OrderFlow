package org.fzl.orderservice.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public record OrderDTO(String id, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                       String deliveryAddress, String status, BigDecimal totalAmount, List<LineDTO> lines) {


    public record LineDTO(String id, String productId, int quantity, BigDecimal unitPrice, BigDecimal discount) {}
}
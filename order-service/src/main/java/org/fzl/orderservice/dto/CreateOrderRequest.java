package org.fzl.orderservice.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank String customerId, @NotNull LocalDate orderDate, LocalDate deliveryDate,
        @NotBlank String deliveryAddress, @NotEmpty List<LineReq> lines) {
    public record LineReq(@NotBlank String productId, @Positive int quantity,
                          @NotNull @PositiveOrZero BigDecimal unitPrice, @PositiveOrZero BigDecimal discount) {}
}
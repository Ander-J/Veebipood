package org.example.askend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        @NotEmpty List<@Valid ProductRequest> products) {

    public record ProductRequest(
            @NotBlank @Size(max = 255) String name,
            @Positive int quantity,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal unitPrice) {
    }
}

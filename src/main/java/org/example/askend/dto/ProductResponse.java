package org.example.askend.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
}

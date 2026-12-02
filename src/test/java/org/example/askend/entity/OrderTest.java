package org.example.askend.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Test
    void totalIsSumOfLineTotals() {
        var order = new Order("ORD-1", OrderStatus.NEW);
        order.addProduct("Hiir", 2, new BigDecimal("7.50"));
        order.addProduct("Klaviatuur", 1, new BigDecimal("89.00"));

        assertThat(order.getProducts().getFirst().getLineTotal()).isEqualByComparingTo("15.00");
        assertThat(order.getTotal()).isEqualByComparingTo("104.00");
    }

    @Test
    void orderWithoutProductsHasZeroTotal() {
        assertThat(new Order("ORD-1", OrderStatus.NEW).getTotal()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsBlankOrderNumber() {
        assertThatThrownBy(() -> new Order(" ", OrderStatus.NEW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMissingStatus() {
        assertThatThrownBy(() -> new Order("ORD-1", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNonPositiveQuantity() {
        var order = new Order("ORD-1", OrderStatus.NEW);

        assertThatThrownBy(() -> order.addProduct("Hiir", 0, BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("quantity");
    }

    @Test
    void rejectsNegativeUnitPrice() {
        var order = new Order("ORD-1", OrderStatus.NEW);

        assertThatThrownBy(() -> order.addProduct("Hiir", 1, new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("unitPrice");
    }

    @Test
    void rejectsBlankProductName() {
        var order = new Order("ORD-1", OrderStatus.NEW);

        assertThatThrownBy(() -> order.addProduct("", 1, BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }
}

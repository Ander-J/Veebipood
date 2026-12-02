package org.example.askend.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "customer_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    private Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Product> products = new ArrayList<>();

    public Order(String orderNumber, OrderStatus status) {
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new IllegalArgumentException("orderNumber must not be blank");
        }
        this.orderNumber = orderNumber;
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Instant.now();
    }

    public void addProduct(String name, int quantity, BigDecimal unitPrice) {
        products.add(new Product(this, name, quantity, unitPrice));
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public BigDecimal getTotal() {
        return products.stream()
                .map(Product::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

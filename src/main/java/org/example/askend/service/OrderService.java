package org.example.askend.service;

import lombok.RequiredArgsConstructor;
import org.example.askend.dto.CreateOrderRequest;
import org.example.askend.dto.OrderResponse;
import org.example.askend.dto.PageResponse;
import org.example.askend.dto.ProductResponse;
import org.example.askend.entity.Order;
import org.example.askend.entity.OrderStatus;
import org.example.askend.exception.OrderNotFoundException;
import org.example.askend.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findOrders(OrderStatus status, int page, int size) {
        var pageable = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id")));

        Page<Order> orders = status == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);

        return PageResponse.from(orders.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse findOrder(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        var order = new Order(nextOrderNumber(), OrderStatus.NEW);
        request.products().forEach(p -> order.addProduct(p.name(), p.quantity(), p.unitPrice()));
        return toResponse(orderRepository.save(order));
    }

    private String nextOrderNumber() {
        return "ORD-%06d".formatted(orderRepository.nextOrderNumberSequence());
    }

    private OrderResponse toResponse(Order order) {
        List<ProductResponse> products = order.getProducts().stream()
                .map(p -> new ProductResponse(p.getId(), p.getName(), p.getQuantity(),
                        p.getUnitPrice(), p.getLineTotal()))
                .toList();

        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getStatus(),
                order.getCreatedAt(), order.getTotal(), products);
    }
}

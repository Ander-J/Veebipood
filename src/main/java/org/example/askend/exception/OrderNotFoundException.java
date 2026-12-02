package org.example.askend.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderNumber) {
        super("Order " + orderNumber + " not found");
    }
}

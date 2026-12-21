package com.ecom.cart_service.exception;

public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(String userId) {
        super("Cart not found for user: " + userId);
    }

    public CartNotFoundException(String message, boolean custom) {
        super(message);
    }
}
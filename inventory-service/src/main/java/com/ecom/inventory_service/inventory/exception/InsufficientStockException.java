package com.ecom.inventory_service.inventory.exception;



public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}

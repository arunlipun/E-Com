package com.ecom.inventory_service.inventory.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStockRequest {

    @NotNull(message = "Available quantity is required")
    @Min(value = 1, message = "Available quantity must be at least 1")
    private Integer availableQuantity;
}
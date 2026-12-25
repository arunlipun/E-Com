package com.ecom.inventory_service.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BulkUpdateStockRequest {

    @NotEmpty(message = "At least one stock update item is required")
    @Valid
    private List<BulkUpdateItem> items;

    @Getter
    @Setter
    public static class BulkUpdateItem {

        @NotNull(message = "Product ID is required")
        @Positive(message = "Product ID must be positive")
        private Long productId;

        @NotNull(message = "Available quantity is required")
        @Min(value = 1, message = "Available quantity must be at least 1")
        private Integer availableQuantity;
    }
}
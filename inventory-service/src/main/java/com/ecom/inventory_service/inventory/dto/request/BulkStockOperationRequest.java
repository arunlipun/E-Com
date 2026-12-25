package com.ecom.inventory_service.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BulkStockOperationRequest {

    @NotEmpty(message = "At least one stock operation item is required")
    @Valid
    private List<StockOperationRequest> items;
}
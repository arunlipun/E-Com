package com.ecom.inventory_service.inventory.service;

import com.ecom.inventory_service.inventory.dto.request.*;
import com.ecom.inventory_service.inventory.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {

    //single operations

    InventoryResponse create(CreateInventoryRequest request);

    InventoryResponse getByProductId(Long productId);

    InventoryResponse updateStock(Long productId, UpdateStockRequest request);

    InventoryResponse reserveStock(StockOperationRequest request);

    InventoryResponse releaseStock(StockOperationRequest request);

    InventoryResponse deductStock(StockOperationRequest request);

    void delete(Long productId);

    List<InventoryResponse> getByProductIds(List<Long> productIds);



    // ==========================================
    // Bulk Operations (New)
    // ==========================================
    List<InventoryResponse> bulkCreate(BulkCreateInventoryRequest request);

    List<InventoryResponse> bulkReserve(BulkStockOperationRequest request);

    List<InventoryResponse> bulkRelease(BulkStockOperationRequest request);

    List<InventoryResponse> bulkDeduct(BulkStockOperationRequest request);

    List<InventoryResponse> bulkUpdate(BulkUpdateStockRequest request);
}
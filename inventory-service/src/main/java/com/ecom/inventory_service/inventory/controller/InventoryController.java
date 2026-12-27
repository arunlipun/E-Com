package com.ecom.inventory_service.inventory.controller;

import com.ecom.inventory_service.common.dto.ApiResponse;
import com.ecom.inventory_service.inventory.dto.request.BulkCreateInventoryRequest;
import com.ecom.inventory_service.inventory.dto.request.BulkStockOperationRequest;
import com.ecom.inventory_service.inventory.dto.request.BulkUpdateStockRequest;
import com.ecom.inventory_service.inventory.dto.request.CreateInventoryRequest;
import com.ecom.inventory_service.inventory.dto.request.StockOperationRequest;
import com.ecom.inventory_service.inventory.dto.request.UpdateStockRequest;
import com.ecom.inventory_service.inventory.dto.response.InventoryResponse;
import com.ecom.inventory_service.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

    private final InventoryService inventoryService;

    // ==================== SINGLE ====================

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryResponse>> create(
            @Valid @RequestBody CreateInventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Inventory created", inventoryService.create(request)));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> getByProductId(
            @PathVariable ("productId") Long productId) {
        return ResponseEntity.ok(
                ApiResponse.success("Inventory fetched", inventoryService.getByProductId(productId)));
    }

    @GetMapping("/bulk")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getByProductIds(
            @RequestParam List<Long> productIds) {
        return ResponseEntity.ok(
                ApiResponse.success("Inventories fetched", inventoryService.getByProductIds(productIds)));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateStock(
            @PathVariable ("productId") Long productId,
            @Valid @RequestBody UpdateStockRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Stock updated", inventoryService.updateStock(productId, request)));
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<InventoryResponse>> reserve(
            @Valid @RequestBody StockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Stock reserved", inventoryService.reserveStock(request)));
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse<InventoryResponse>> release(
            @Valid @RequestBody StockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Stock released", inventoryService.releaseStock(request)));
    }

    @PostMapping("/deduct")
    public ResponseEntity<ApiResponse<InventoryResponse>> deduct(
            @Valid @RequestBody StockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Stock deducted", inventoryService.deductStock(request)));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable ("productId") Long productId) {
        inventoryService.delete(productId);
        return ResponseEntity.ok(ApiResponse.success("Inventory deleted", null));
    }

    // ==================== BULK ====================

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> bulkCreate(
            @Valid @RequestBody BulkCreateInventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bulk inventory created", inventoryService.bulkCreate(request)));
    }

    @PutMapping("/bulk")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> bulkUpdate(
            @Valid @RequestBody BulkUpdateStockRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Bulk stock updated", inventoryService.bulkUpdate(request)));
    }

    @PostMapping("/bulk/reserve")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> bulkReserve(
            @Valid @RequestBody BulkStockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Bulk stock reserved", inventoryService.bulkReserve(request)));
    }

    @PostMapping("/bulk/release")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> bulkRelease(
            @Valid @RequestBody BulkStockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Bulk stock released", inventoryService.bulkRelease(request)));
    }

    @PostMapping("/bulk/deduct")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> bulkDeduct(
            @Valid @RequestBody BulkStockOperationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Bulk stock deducted", inventoryService.bulkDeduct(request)));
    }
}
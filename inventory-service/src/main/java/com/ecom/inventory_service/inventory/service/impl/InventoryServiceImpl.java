package com.ecom.inventory_service.inventory.service.impl;

import com.ecom.inventory_service.inventory.dto.request.*;
import com.ecom.inventory_service.inventory.dto.response.InventoryResponse;
import com.ecom.inventory_service.inventory.entity.Inventory;
import com.ecom.inventory_service.inventory.exception.InsufficientStockException;
import com.ecom.inventory_service.inventory.exception.InventoryNotFoundException;
import com.ecom.inventory_service.inventory.mapper.InventoryMapper;
import com.ecom.inventory_service.inventory.repository.InventoryRepository;
import com.ecom.inventory_service.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    @Override
    public InventoryResponse create(CreateInventoryRequest request) {
        if (inventoryRepository.existsByProductIdAndDeletedFalse(request.getProductId())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product id: " + request.getProductId());
        }

        Inventory inventory = inventoryMapper.toEntity(request);
        Inventory saved = inventoryRepository.save(inventory);
        return inventoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getByProductId(Long productId) {
        Inventory inventory = findOrThrow(productId);
        return inventoryMapper.toResponse(inventory);
    }

    @Override
    public InventoryResponse updateStock(Long productId, UpdateStockRequest request) {
        Inventory inventory = findOrThrow(productId);
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        Inventory saved = inventoryRepository.save(inventory);
        return inventoryMapper.toResponse(saved);
    }

    @Override
    public InventoryResponse reserveStock(StockOperationRequest request) {
        int updated = inventoryRepository.reserveStock(request.getProductId(), request.getQuantity());
        if (updated == 0) {
            validateForOperation(request, "reserve");
        }
        return getByProductId(request.getProductId());
    }

    @Override
    public InventoryResponse releaseStock(StockOperationRequest request) {
        int updated = inventoryRepository.releaseStock(request.getProductId(), request.getQuantity());
        if (updated == 0) {
            validateForOperation(request, "release");
        }
        return getByProductId(request.getProductId());
    }

    @Override
    public InventoryResponse deductStock(StockOperationRequest request) {
        int updated = inventoryRepository.deductStock(request.getProductId(), request.getQuantity());
        if (updated == 0) {
            validateForOperation(request, "deduct");
        }
        return getByProductId(request.getProductId());
    }

    @Override
    public void delete(Long productId) {
        Inventory inventory = findOrThrow(productId);
        inventory.setDeleted(true);
        inventoryRepository.save(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getByProductIds(List<Long> productIds) {
        return inventoryRepository.findByProductIdInAndDeletedFalse(productIds)
                .stream()
                .map(inventoryMapper::toResponse)
                .toList();
    }

    private Inventory findOrThrow(Long productId) {
        return inventoryRepository.findByProductIdAndDeletedFalse(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));
    }

    private void validateForOperation(StockOperationRequest request, String operation) {
        Inventory inventory = inventoryRepository.findByProductIdAndDeletedFalse(request.getProductId())
                .orElseThrow(() -> new InventoryNotFoundException(request.getProductId()));

        if ("reserve".equals(operation)) {
            throw new InsufficientStockException(
                    "Insufficient available stock for product id: " + request.getProductId()
                            + ". Available: " + inventory.getAvailableQuantity()
                            + ", Requested: " + request.getQuantity());
        } else if ("release".equals(operation)) {
            throw new InsufficientStockException(
                    "Cannot release more than reserved for product id: " + request.getProductId()
                            + ". Reserved: " + inventory.getReservedQuantity()
                            + ", Requested: " + request.getQuantity());
        } else {
            throw new InsufficientStockException(
                    "Cannot deduct more than reserved for product id: " + request.getProductId()
                            + ". Reserved: " + inventory.getReservedQuantity()
                            + ", Requested: " + request.getQuantity());
        }
    }

    // ==========================================
    // Bulk Operations (New)
    // ==========================================

    @Override
    public List<InventoryResponse>bulkCreate(BulkCreateInventoryRequest request){
        List<Inventory>tosave=new ArrayList<>();
        for(CreateInventoryRequest item:request.getItems()){
            if(inventoryRepository.existsByProductIdAndDeletedFalse(item.getProductId())){
                log.warn("Skipping Duplicate Inventory for product id :{}",item.getProductId());
                continue;
            }
            tosave.add(inventoryMapper.toEntity(item));
        }
        List<Inventory>saved=inventoryRepository.saveAll(tosave);
        return saved.stream()
                .map(inventoryMapper::toResponse).toList();
    }

    //bulk reserve
    @Override
    public List<InventoryResponse>bulkReserve(BulkStockOperationRequest request){
        for(StockOperationRequest item:request.getItems()){
            int updated=inventoryRepository.reserveStock(item.getProductId(), item.getQuantity());
            if(updated==0){
                validateForOperation(item, "reserve");
            }
        }
        return fetchResponses(request);
    }

    //bulk release
    @Override
    public List<InventoryResponse> bulkRelease(BulkStockOperationRequest request) {
        for (StockOperationRequest item : request.getItems()) {
            int updated = inventoryRepository.releaseStock(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                validateForOperation(item, "release");
            }
        }
        return fetchResponses(request);
    }

    //bulk deduct
    @Override
    public List<InventoryResponse> bulkDeduct(BulkStockOperationRequest request) {
        for (StockOperationRequest item : request.getItems()) {
            int updated = inventoryRepository.deductStock(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                validateForOperation(item, "deduct");
            }
        }
        return fetchResponses(request);
    }


    //bulk update
    @Override
    public List<InventoryResponse> bulkUpdate(BulkUpdateStockRequest request) {
        List<Inventory> updatedInventories = new ArrayList<>();
        for (BulkUpdateStockRequest.BulkUpdateItem item : request.getItems()) {
            Inventory inventory = findOrThrow(item.getProductId());
            inventory.setAvailableQuantity(item.getAvailableQuantity());
            updatedInventories.add(inventory);
        }
        List<Inventory> saved = inventoryRepository.saveAll(updatedInventories);
        return saved.stream().map(inventoryMapper::toResponse).toList();
    }



    // ==========================================
    // Helpers
    // ==========================================



    private List<InventoryResponse> fetchResponses(BulkStockOperationRequest request) {
        List<Long> productIds = request.getItems().stream()
                .map(StockOperationRequest::getProductId)
                .toList();
        return getByProductIds(productIds);
    }



}
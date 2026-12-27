package com.ecom.inventory_service.inventory.service.impl;

import com.ecom.inventory_service.inventory.client.ProductClient;
import com.ecom.inventory_service.inventory.dto.request.BulkCreateInventoryRequest;
import com.ecom.inventory_service.inventory.dto.request.BulkStockOperationRequest;
import com.ecom.inventory_service.inventory.dto.request.BulkUpdateStockRequest;
import com.ecom.inventory_service.inventory.dto.request.CreateInventoryRequest;
import com.ecom.inventory_service.inventory.dto.request.StockOperationRequest;
import com.ecom.inventory_service.inventory.dto.request.UpdateStockRequest;
import com.ecom.inventory_service.inventory.dto.response.InventoryResponse;
import com.ecom.inventory_service.inventory.dto.response.ProductApiResponse;
import com.ecom.inventory_service.inventory.entity.Inventory;
import com.ecom.inventory_service.inventory.exception.InsufficientStockException;
import com.ecom.inventory_service.inventory.exception.InventoryNotFoundException;
import com.ecom.inventory_service.inventory.exception.ProductNotFoundException;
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
    private final ProductClient productClient;

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    // ==================== SINGLE ====================

    @Override
    public InventoryResponse create(CreateInventoryRequest request) {
        ProductApiResponse apiResponse = productClient.getProductById(request.getProductId());
        if (apiResponse == null || apiResponse.getData() == null) {
            throw new ProductNotFoundException(request.getProductId());
        }
        if (inventoryRepository.existsByProductIdAndDeletedFalse(request.getProductId())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product id: " + request.getProductId());
        }
        Inventory saved = inventoryRepository.save(inventoryMapper.toEntity(request));
        return inventoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getByProductId(Long productId) {
        return inventoryMapper.toResponse(findOrThrow(productId));
    }

    @Override
    public InventoryResponse updateStock(Long productId, UpdateStockRequest request) {
        Inventory inventory = findOrThrow(productId);
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        return inventoryMapper.toResponse(inventoryRepository.save(inventory));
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

    // ==================== BULK ====================

    @Override
    public List<InventoryResponse> bulkCreate(BulkCreateInventoryRequest request) {
        List<Inventory> toSave = new ArrayList<>();
        for (CreateInventoryRequest item : request.getItems()) {
            ProductApiResponse apiResponse = productClient.getProductById(item.getProductId());
            if (apiResponse == null || apiResponse.getData() == null) {
                throw new ProductNotFoundException(item.getProductId());
            }
            if (inventoryRepository.existsByProductIdAndDeletedFalse(item.getProductId())) {
                log.warn("Skipping duplicate inventory for product id: {}", item.getProductId());
                continue;
            }
            toSave.add(inventoryMapper.toEntity(item));
        }
        List<Inventory> saved = inventoryRepository.saveAll(toSave);
        return saved.stream().map(inventoryMapper::toResponse).toList();
    }

    @Override
    public List<InventoryResponse> bulkReserve(BulkStockOperationRequest request) {
        for (StockOperationRequest item : request.getItems()) {
            int updated = inventoryRepository.reserveStock(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                validateForOperation(item, "reserve");
            }
        }
        return fetchResponses(request);
    }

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

    // ==================== HELPERS ====================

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

    private List<InventoryResponse> fetchResponses(BulkStockOperationRequest request) {
        List<Long> productIds = request.getItems().stream()
                .map(StockOperationRequest::getProductId)
                .toList();
        return getByProductIds(productIds);
    }
}
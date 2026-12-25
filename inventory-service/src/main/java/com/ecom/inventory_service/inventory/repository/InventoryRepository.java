package com.ecom.inventory_service.inventory.repository;

import com.ecom.inventory_service.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndDeletedFalse(Long productId);

    boolean existsByProductIdAndDeletedFalse(Long productId);

    List<Inventory> findByProductIdInAndDeletedFalse(List<Long> productIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.availableQuantity = i.availableQuantity - :quantity,
            i.reservedQuantity = i.reservedQuantity + :quantity
        WHERE i.productId = :productId
          AND i.deleted = false
          AND i.availableQuantity >= :quantity
        """)
    int reserveStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.reservedQuantity = i.reservedQuantity - :quantity,
            i.availableQuantity = i.availableQuantity + :quantity
        WHERE i.productId = :productId
          AND i.deleted = false
          AND i.reservedQuantity >= :quantity
        """)
    int releaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.reservedQuantity = i.reservedQuantity - :quantity
        WHERE i.productId = :productId
          AND i.deleted = false
          AND i.reservedQuantity >= :quantity
        """)
    int deductStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
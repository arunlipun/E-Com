package com.ecom.product_service.product.repository;


import com.ecom.product_service.product.enitty.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByCategoryIdAndDeletedFalse(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findByNameContainingIgnoreCaseAndDeletedFalse(String name, Pageable pageable);

    @Query(value = """
    SELECT p FROM Product p
    JOIN FETCH p.category c
    WHERE p.deleted = false
      AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
        OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')))
    """,
            countQuery = """
    SELECT COUNT(p) FROM Product p
    WHERE p.deleted = false
      AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
        OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Product> search(@Param("q") String q, Pageable pageable);

    boolean existsByCategoryIdAndDeletedFalse(Long categoryId);
}
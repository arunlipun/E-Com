package com.ecom.product_service.product.enitty;

import com.ecom.product_service.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(
        name = "products",
        indexes = {
                @Index(name = "idx_products_category", columnList = "category_id"),  // ✅ category_id
                @Index(name = "idx_products_deleted", columnList = "deleted")        // ✅ deleted (typo fix)
        }
)
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,  length = 250)
    private String name;

    @Column(columnDefinition = "TEXT")
    private  String description;


    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;


    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="category_id",nullable = false, foreignKey = @ForeignKey(name = "fk_products_category"))

    private Category category;

    @Version
    @Column(nullable = false)
    private Long version = 0L;





}

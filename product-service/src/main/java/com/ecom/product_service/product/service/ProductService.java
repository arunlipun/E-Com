package com.ecom.product_service.product.service;

import com.ecom.product_service.product.dto.request.CreateProductRequest;
import com.ecom.product_service.product.dto.request.UpdateProductRequest;
import com.ecom.product_service.product.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse create(CreateProductRequest request);

    ProductResponse getById(Long id);

    Page<ProductResponse> getAll(Pageable pageable);

    Page<ProductResponse> getByCategory(Long categoryId, Pageable pageable);

    Page<ProductResponse> search(String query, Pageable pageable);

    ProductResponse update(Long id, UpdateProductRequest request);

    void delete(Long id);
}
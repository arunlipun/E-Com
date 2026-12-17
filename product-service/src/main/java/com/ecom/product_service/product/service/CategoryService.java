package com.ecom.product_service.product.service;


import com.ecom.product_service.product.dto.request.CategoryRequest;
import com.ecom.product_service.product.dto.response.CategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    CategoryResponse getById(Long id);

    Page<CategoryResponse> getAll(Pageable pageable);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}
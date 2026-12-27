package com.ecom.inventory_service.inventory.client;

import com.ecom.inventory_service.inventory.dto.response.ProductApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name =
                "product-service",
        path = "/api/v1/products"
)
public interface ProductClient {
    @GetMapping("/{id}")
    ProductApiResponse getProductById(@PathVariable("id") Long id);
}

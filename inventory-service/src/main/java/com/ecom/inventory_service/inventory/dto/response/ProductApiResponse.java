package com.ecom.inventory_service.inventory.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProductApiResponse {

    private boolean success;
    private String message;
    private ProductResponse data;
    private LocalDateTime timestamp;
}

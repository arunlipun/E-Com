package com.ecom.cart_service.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Getter
@Setter
public class ProductApiResponse {
    private boolean success;
    private String message;
    private ProductResponse data;
    private String timestamp;
}

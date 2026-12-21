package com.ecom.cart_service.service;

import com.ecom.cart_service.dto.request.AddToCartRequest;
import com.ecom.cart_service.dto.request.UpdateCartItemRequest;
import com.ecom.cart_service.dto.response.CartResponse;

public interface CartService {

    CartResponse addItem(String userId, AddToCartRequest request);

    CartResponse getCart(String userId);

    CartResponse updateItemQuantity(String userId, Long productId, UpdateCartItemRequest request);

    CartResponse removeItem(String userId, Long productId);

    void clearCart(String userId);
}
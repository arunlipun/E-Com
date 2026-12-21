package com.ecom.cart_service.mapper;



import com.ecom.cart_service.dto.response.CartItemResponse;
import com.ecom.cart_service.dto.response.CartResponse;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CartMapper {

    public CartResponse toResponse(Cart cart) {
        if (cart == null) {
            return null;
        }

        CartResponse response = new CartResponse();
        response.setUserId(cart.getUserId());
        response.setTotalAmount(cart.getTotalAmount());
        response.setUpdatedAt(cart.getUpdatedAt());
        response.setItems(toItemResponses(cart.getItems()));

        return response;
    }

    private List<CartItemResponse> toItemResponses(List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
                .map(this::toItemResponse)
                .toList();
    }

    public CartItemResponse toItemResponse(CartItem item) {
        if (item == null) {
            return null;
        }

        CartItemResponse response = new CartItemResponse();
        response.setProductId(item.getProductId());
        response.setProductName(item.getProductName());
        response.setUnitPrice(item.getUnitPrice());
        response.setQuantity(item.getQuantity());
        response.setSubtotal(item.getSubtotal());

        return response;
    }
}

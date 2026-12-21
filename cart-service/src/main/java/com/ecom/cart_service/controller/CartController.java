package com.ecom.cart_service.controller;

import com.ecom.cart_service.dto.request.AddToCartRequest;
import com.ecom.cart_service.dto.request.UpdateCartItemRequest;
import com.ecom.cart_service.dto.response.ApiResponse;
import com.ecom.cart_service.dto.response.CartResponse;
import com.ecom.cart_service.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // ADD ITEM TO CART
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody AddToCartRequest request) {
        CartResponse response = cartService.addItem(userId, request);
        return ResponseEntity.ok(
                ApiResponse.success("Item added to cart", response));
    }

    // GET CART
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @RequestHeader("X-User-Id") String userId) {
        CartResponse response = cartService.getCart(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Cart fetched", response));
    }

    // UPDATE ITEM QUANTITY
    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItemQuantity(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        CartResponse response = cartService.updateItemQuantity(userId, productId, request);
        return ResponseEntity.ok(
                ApiResponse.success("Cart item updated", response));
    }

    // REMOVE ITEM
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long productId) {
        CartResponse response = cartService.removeItem(userId, productId);
        return ResponseEntity.ok(
                ApiResponse.success("Item removed from cart", response));
    }

    // CLEAR CART
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(
            @RequestHeader("X-User-Id") String userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Cart cleared", null));
    }
}
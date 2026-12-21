package com.ecom.cart_service.service.impl;

import com.ecom.cart_service.client.ProductClient;
import com.ecom.cart_service.dto.request.AddToCartRequest;
import com.ecom.cart_service.dto.request.UpdateCartItemRequest;
import com.ecom.cart_service.dto.response.CartResponse;
import com.ecom.cart_service.dto.response.ProductApiResponse;
import com.ecom.cart_service.dto.response.ProductResponse;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.entity.CartItem;
import com.ecom.cart_service.exception.CartNotFoundException;
import com.ecom.cart_service.exception.ProductNotFoundException;
import com.ecom.cart_service.mapper.CartMapper;
import com.ecom.cart_service.repository.CartRepository;
import com.ecom.cart_service.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final long CART_TTL_SECONDS = 604800L; // 7 days

    private final CartRepository cartRepository;
    private final ProductClient productClient;
    private final CartMapper cartMapper;

    @Override
    public CartResponse addItem(String userId, AddToCartRequest request) {
        ProductApiResponse apiResponse = productClient.getProductById(request.getProductId());
        if (apiResponse == null || apiResponse.getData() == null) {
            throw new ProductNotFoundException(request.getProductId());
        }

        ProductResponse product = apiResponse.getData();

        Cart cart = cartRepository.findById(userId)
                .orElseGet(() -> Cart.builder()
                        .userId(userId)
                        .ttl(CART_TTL_SECONDS)
                        .build());

        CartItem item = CartItem.builder()
                .productId(product.getId())
                .productName(product.getName())
                .unitPrice(product.getPrice())
                .quantity(request.getQuantity())
                .build();

        cart.addItem(item);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toResponse(saved);
    }

    @Override
    public CartResponse getCart(String userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));
        return cartMapper.toResponse(cart);
    }

    @Override
    public CartResponse updateItemQuantity(String userId, Long productId, UpdateCartItemRequest request) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));

        cart.updateItemQuantity(productId, request.getQuantity());
        Cart saved = cartRepository.save(cart);
        return cartMapper.toResponse(saved);
    }

    @Override
    public CartResponse removeItem(String userId, Long productId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));

        cart.removeItem(productId);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toResponse(saved);
    }

    @Override
    public void clearCart(String userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));

        cart.clear();
        cartRepository.save(cart);
    }
}
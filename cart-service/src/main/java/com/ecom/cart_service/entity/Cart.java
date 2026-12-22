package com.ecom.cart_service.entity;

import com.ecom.cart_service.exception.CartNotFoundException;
import com.ecom.cart_service.exception.ProductNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash(value = "cart")
public class Cart {
    @Id
    private String userId;


    @Indexed
    @Builder.Default
    private List<CartItem> items =new ArrayList<>();

    private BigDecimal totalAmount;

    private LocalDateTime updatedAt;

    @TimeToLive
    private Long ttl;

    public void addItem(CartItem newItem){
        Optional<CartItem>existing=items.stream()
                .filter(item->item.getProductId().equals(newItem.getProductId()))
                .findFirst();
        if(existing.isPresent()){
            CartItem item=existing.get();
            item.setQuantity(item.getQuantity() + newItem.getQuantity());

            item.setUnitPrice(newItem.getUnitPrice());
            item.setProductName(newItem.getProductName());
        }else {
            items.add(newItem);
        }
        recalculateTotal();
        this.updatedAt=LocalDateTime.now();
    }

    public void updateItemQuantity(Long productId , Integer newQuantity){
        CartItem item= items.stream()
                .filter(cartitem->cartitem.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(()->new ProductNotFoundException(productId));
        item.setQuantity(newQuantity);
        recalculateTotal();
        this.updatedAt=LocalDateTime.now();

    }
    public void removeItem(Long productId){
        items.clear();
        recalculateTotal();
        this.updatedAt=LocalDateTime.now();
    }

    public void clear(){
        items.clear();
        recalculateTotal();
        this.updatedAt=LocalDateTime.now();
    }

    public void recalculateTotal(){
        this.totalAmount=items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

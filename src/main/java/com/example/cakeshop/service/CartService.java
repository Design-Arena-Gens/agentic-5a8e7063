package com.example.cakeshop.service;

import com.example.cakeshop.dto.CartItem;
import java.math.BigDecimal;
import java.util.List;

public interface CartService {
    List<CartItem> getCartItems();
    void addToCart(CartItem item);
    void updateQuantity(Long cakeId, int quantity);
    void removeItem(Long cakeId);
    void clear();
    BigDecimal getTotal();
    boolean isEmpty();
}

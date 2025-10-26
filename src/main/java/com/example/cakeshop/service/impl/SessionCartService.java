package com.example.cakeshop.service.impl;

import com.example.cakeshop.dto.CartItem;
import com.example.cakeshop.service.CartService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

@Component
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class SessionCartService implements CartService {

    private final List<CartItem> items = new ArrayList<>();

    @Override
    public List<CartItem> getCartItems() {
        return new ArrayList<>(items);
    }

    @Override
    public void addToCart(CartItem item) {
        Optional<CartItem> existing = items.stream()
            .filter(cartItem -> cartItem.getCakeId().equals(item.getCakeId()))
            .findFirst();
        if (existing.isPresent()) {
            CartItem cartItem = existing.get();
            cartItem.setQuantity(cartItem.getQuantity() + item.getQuantity());
            cartItem.setMessage(item.getMessage());
            cartItem.setFrosting(item.getFrosting());
        } else {
            items.add(item);
        }
    }

    @Override
    public void updateQuantity(Long cakeId, int quantity) {
        items.stream()
            .filter(item -> item.getCakeId().equals(cakeId))
            .findFirst()
            .ifPresent(item -> item.setQuantity(Math.max(1, quantity)));
    }

    @Override
    public void removeItem(Long cakeId) {
        items.removeIf(item -> item.getCakeId().equals(cakeId));
    }

    @Override
    public void clear() {
        items.clear();
    }

    @Override
    public BigDecimal getTotal() {
        return items.stream()
            .map(CartItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }
}

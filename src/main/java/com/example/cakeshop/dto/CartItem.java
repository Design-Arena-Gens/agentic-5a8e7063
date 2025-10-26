package com.example.cakeshop.dto;

import java.math.BigDecimal;

public class CartItem {
    private Long cakeId;
    private String cakeName;
    private BigDecimal price;
    private int quantity;
    private String message;
    private String frosting;

    public CartItem() {
    }

    public CartItem(Long cakeId, String cakeName, BigDecimal price, int quantity) {
        this.cakeId = cakeId;
        this.cakeName = cakeName;
        this.price = price;
        this.quantity = quantity;
    }

    public Long getCakeId() {
        return cakeId;
    }

    public void setCakeId(Long cakeId) {
        this.cakeId = cakeId;
    }

    public String getCakeName() {
        return cakeName;
    }

    public void setCakeName(String cakeName) {
        this.cakeName = cakeName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFrosting() {
        return frosting;
    }

    public void setFrosting(String frosting) {
        this.frosting = frosting;
    }

    public BigDecimal getLineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}

package com.example.cakeshop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderSummary {
    private long orderCount;
    private BigDecimal revenue;
    private long customers;
    private LocalDateTime generatedAt = LocalDateTime.now();

    public OrderSummary() {
    }

    public OrderSummary(long orderCount, BigDecimal revenue, long customers) {
        this.orderCount = orderCount;
        this.revenue = revenue;
        this.customers = customers;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    public long getCustomers() {
        return customers;
    }

    public void setCustomers(long customers) {
        this.customers = customers;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}

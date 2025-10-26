package com.example.cakeshop.service;

import java.math.BigDecimal;

public interface PaymentService {
    boolean simulatePayment(String method, BigDecimal amount);
}

package com.example.cakeshop.service.impl;

import com.example.cakeshop.service.PaymentService;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DummyPaymentService implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(DummyPaymentService.class);

    @Override
    public boolean simulatePayment(String method, BigDecimal amount) {
        log.info("Simulating payment - method: {}, amount: {}", method, amount);
        return amount != null && amount.compareTo(BigDecimal.ZERO) >= 0;
    }
}

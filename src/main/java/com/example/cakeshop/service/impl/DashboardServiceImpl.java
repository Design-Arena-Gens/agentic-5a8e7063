package com.example.cakeshop.service.impl;

import com.example.cakeshop.dto.OrderSummary;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.repository.OrderRepository;
import com.example.cakeshop.repository.UserRepository;
import com.example.cakeshop.service.DashboardService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public DashboardServiceImpl(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public OrderSummary getSummary() {
        long totalOrders = orderRepository.count();
        BigDecimal revenue = orderRepository.totalRevenueBetween(null, null);
        long customers = userRepository.count();
        return new OrderSummary(totalOrders, revenue, customers);
    }
}

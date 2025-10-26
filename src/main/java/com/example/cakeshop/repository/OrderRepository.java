package com.example.cakeshop.repository;

import com.example.cakeshop.model.Order;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.model.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    long countByStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE (:start IS NULL OR o.createdAt >= :start) AND (:end IS NULL OR o.createdAt <= :end)")
    BigDecimal totalRevenueBetween(@Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end);
}

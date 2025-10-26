package com.example.cakeshop.service;

import com.example.cakeshop.dto.CartItem;
import com.example.cakeshop.dto.CheckoutForm;
import com.example.cakeshop.model.Order;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.model.User;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface OrderService {
    Order placeOrder(User user, List<CartItem> cartItems, CheckoutForm checkoutForm, MultipartFile customDesign);
    List<Order> findOrdersForUser(User user);
    List<Order> findAllOrders();
    Order updateStatus(Long orderId, OrderStatus status);
    Order findById(Long orderId);
    void recalculateRatings();
}

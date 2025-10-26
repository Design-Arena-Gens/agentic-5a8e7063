package com.example.cakeshop.service.impl;

import com.example.cakeshop.dto.CartItem;
import com.example.cakeshop.dto.CheckoutForm;
import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.Order;
import com.example.cakeshop.model.OrderItem;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.model.Review;
import com.example.cakeshop.model.User;
import com.example.cakeshop.repository.CakeRepository;
import com.example.cakeshop.repository.OrderRepository;
import com.example.cakeshop.repository.ReviewRepository;
import com.example.cakeshop.service.OrderService;
import com.example.cakeshop.service.PaymentService;
import com.example.cakeshop.service.StorageService;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CakeRepository cakeRepository;
    private final ReviewRepository reviewRepository;
    private final PaymentService paymentService;
    private final StorageService storageService;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CakeRepository cakeRepository,
                            ReviewRepository reviewRepository,
                            PaymentService paymentService,
                            StorageService storageService) {
        this.orderRepository = orderRepository;
        this.cakeRepository = cakeRepository;
        this.reviewRepository = reviewRepository;
        this.paymentService = paymentService;
        this.storageService = storageService;
    }

    @Override
    public Order placeOrder(User user, List<CartItem> cartItems, CheckoutForm checkoutForm, MultipartFile customDesign) {
        if (!paymentService.simulatePayment(checkoutForm.getPaymentMethod(),
            cartItems.stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add))) {
            throw new IllegalStateException("Payment simulation failed");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(checkoutForm.getShippingAddress());
        order.setSpecialInstructions(checkoutForm.getSpecialInstructions());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setCustomDesignPath(storeDesign(customDesign));

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Cake cake = cakeRepository.findById(cartItem.getCakeId())
                .orElseThrow(() -> new EntityNotFoundException("Cake not found"));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setCake(cake);
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cake.getPrice());
            item.setMessage(cartItem.getMessage());
            item.setFrosting(cartItem.getFrosting());
            order.getItems().add(item);

            total = total.add(cake.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        recalculateRatings();
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findOrdersForUser(User user) {
        return orderRepository.findByUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Order updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Order findById(Long orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));
    }

    @Override
    public void recalculateRatings() {
        cakeRepository.findAll().forEach(cake -> {
            List<Review> reviews = reviewRepository.findByCake(cake);
            double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0);
            cake.setAverageRating(Math.round(average * 10.0) / 10.0);
            cakeRepository.save(cake);
        });
    }

    private String storeDesign(MultipartFile customDesign) {
        if (customDesign == null || customDesign.isEmpty()) {
            return null;
        }
        try {
            return storageService.storeCustomDesign(customDesign);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store custom design", e);
        }
    }
}

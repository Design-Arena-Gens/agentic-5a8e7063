package com.example.cakeshop.controller;

import com.example.cakeshop.dto.CartItem;
import com.example.cakeshop.dto.CheckoutForm;
import com.example.cakeshop.model.Order;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.model.User;
import com.example.cakeshop.service.CartService;
import com.example.cakeshop.service.OrderService;
import com.example.cakeshop.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping
@PreAuthorize("isAuthenticated()")
public class OrderController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    public OrderController(CartService cartService, OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        model.addAttribute("items", cartService.getCartItems());
        model.addAttribute("total", cartService.getTotal());
        model.addAttribute("form", new CheckoutForm());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@Valid @ModelAttribute("form") CheckoutForm form,
                             BindingResult bindingResult,
                             @RequestParam(name = "customDesign", required = false) MultipartFile customDesign,
                             Model model,
                             Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", cartService.getCartItems());
            model.addAttribute("total", cartService.getTotal());
            return "checkout";
        }
        if (cartService.isEmpty()) {
            bindingResult.reject("cart.empty", "Your cart is empty");
            return "checkout";
        }
        User user = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("User not found"));
        List<CartItem> items = cartService.getCartItems();
        Order order;
        try {
            order = orderService.placeOrder(user, items, form, customDesign);
        } catch (IllegalStateException ex) {
            bindingResult.reject("payment.failed", ex.getMessage());
            model.addAttribute("items", items);
            model.addAttribute("total", cartService.getTotal());
            return "checkout";
        }
        cartService.clear();
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/orders")
    public String myOrders(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("User not found"));
        model.addAttribute("orders", orderService.findOrdersForUser(user));
        return "orders";
    }

    @GetMapping("/orders/{orderId}")
    public String orderDetails(@PathVariable Long orderId, Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("User not found"));
        Order order = orderService.findById(orderId);
        if (!order.getUser().getId().equals(user.getId()) && !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new IllegalStateException("Access denied");
        }
        model.addAttribute("order", order);
        return "order-details";
    }

    @PostMapping("/admin/orders/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateStatus(@PathVariable Long orderId,
                               @RequestParam OrderStatus status) {
        orderService.updateStatus(orderId, status);
        return "redirect:/admin/orders";
    }
}

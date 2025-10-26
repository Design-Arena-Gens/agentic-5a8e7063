package com.example.cakeshop.controller;

import com.example.cakeshop.dto.CartItem;
import com.example.cakeshop.model.Cake;
import com.example.cakeshop.service.CakeService;
import com.example.cakeshop.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("isAuthenticated()")
public class CartController {

    private final CakeService cakeService;
    private final CartService cartService;

    public CartController(CakeService cakeService, CartService cartService) {
        this.cakeService = cakeService;
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String viewCart(Model model) {
        model.addAttribute("items", cartService.getCartItems());
        model.addAttribute("total", cartService.getTotal());
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long cakeId,
                             @RequestParam(defaultValue = "1") int quantity,
                             @RequestParam(required = false) String message,
                             @RequestParam(required = false) String frosting,
                             HttpServletRequest request) {
        Cake cake = cakeService.findById(cakeId)
            .orElseThrow(() -> new IllegalArgumentException("Cake not found"));
        CartItem item = new CartItem(cake.getId(), cake.getName(), cake.getPrice(), Math.max(1, quantity));
        item.setMessage(message);
        item.setFrosting(frosting);
        cartService.addToCart(item);
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/cart");
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long cakeId, @RequestParam int quantity) {
        cartService.updateQuantity(cakeId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeItem(@RequestParam Long cakeId) {
        cartService.removeItem(cakeId);
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart() {
        cartService.clear();
        return "redirect:/cart";
    }
}

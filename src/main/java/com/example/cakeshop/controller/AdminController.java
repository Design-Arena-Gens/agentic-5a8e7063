package com.example.cakeshop.controller;

import com.example.cakeshop.dto.CakeFilter;
import com.example.cakeshop.dto.OrderSummary;
import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.OrderStatus;
import com.example.cakeshop.model.User;
import com.example.cakeshop.service.CakeService;
import com.example.cakeshop.service.DashboardService;
import com.example.cakeshop.service.OrderService;
import com.example.cakeshop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final CakeService cakeService;
    private final OrderService orderService;
    private final UserService userService;
    private final DashboardService dashboardService;

    public AdminController(CakeService cakeService,
                           OrderService orderService,
                           UserService userService,
                           DashboardService dashboardService) {
        this.cakeService = cakeService;
        this.orderService = orderService;
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(Model model) {
        OrderSummary summary = dashboardService.getSummary();
        model.addAttribute("summary", summary);
        model.addAttribute("recentOrders", orderService.findAllOrders().stream().limit(5).toList());
        model.addAttribute("totalCakes", cakeService.getFeaturedCakes().size());
        return "admin/dashboard";
    }

    @GetMapping("/cakes")
    public String cakes(@ModelAttribute("filter") CakeFilter filter,
                        @RequestParam(value = "page", defaultValue = "0") int page,
                        Model model) {
        Page<Cake> cakePage = cakeService.getCakes(filter, PageRequest.of(page, 12));
        model.addAttribute("cakes", cakePage);
        return "admin/cakes";
    }

    @GetMapping("/cakes/new")
    public String newCake(Model model) {
        model.addAttribute("cake", new Cake());
        return "admin/cake-form";
    }

    @GetMapping("/cakes/{id}/edit")
    public String editCake(@PathVariable Long id, Model model) {
        Cake cake = cakeService.findById(id).orElseThrow(() -> new IllegalArgumentException("Cake not found"));
        model.addAttribute("cake", cake);
        return "admin/cake-form";
    }

    @PostMapping("/cakes")
    public String saveCake(@Valid @ModelAttribute("cake") Cake cake,
                           BindingResult bindingResult,
                           @RequestParam("imageFile") MultipartFile imageFile) {
        if (bindingResult.hasErrors()) {
            return "admin/cake-form";
        }
        cakeService.saveCake(cake, imageFile);
        return "redirect:/admin/cakes";
    }

    @PostMapping("/cakes/{id}/delete")
    public String deleteCake(@PathVariable Long id) {
        cakeService.deleteCake(id);
        return "redirect:/admin/cakes";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }
}

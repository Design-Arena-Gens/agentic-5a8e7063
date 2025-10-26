package com.example.cakeshop.controller;

import com.example.cakeshop.dto.CakeFilter;
import com.example.cakeshop.model.Cake;
import com.example.cakeshop.service.CakeService;
import com.example.cakeshop.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final CakeService cakeService;
    private final ReviewService reviewService;

    public HomeController(CakeService cakeService, ReviewService reviewService) {
        this.cakeService = cakeService;
        this.reviewService = reviewService;
    }

    @GetMapping("/")
    public String home(@ModelAttribute("filter") CakeFilter filter,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       Model model) {
        Pageable pageable = PageRequest.of(page, 9, resolveSort(filter));
        Page<Cake> cakes = cakeService.getCakes(filter, pageable);
        model.addAttribute("cakes", cakes);
        model.addAttribute("featuredCakes", cakeService.getFeaturedCakes());
        model.addAttribute("filter", filter);
        return "home";
    }

    @GetMapping("/cakes/{id}")
    public String cakeDetails(@PathVariable Long id, Model model) {
        Cake cake = cakeService.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Cake not found"));
        model.addAttribute("cake", cake);
        model.addAttribute("reviews", reviewService.getReviews(cake));
        return "cake-details";
    }

    private Sort resolveSort(CakeFilter filter) {
        if (filter == null || filter.getSort() == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (filter.getSort()) {
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}

package com.example.cakeshop.config;

import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.User;
import com.example.cakeshop.model.UserRole;
import com.example.cakeshop.repository.CakeRepository;
import com.example.cakeshop.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CakeRepository cakeRepository;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           CakeRepository cakeRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cakeRepository = cakeRepository;
    }

    @PostConstruct
    public void init() {
        userRepository.findByEmail("admin@cakeshop.com").orElseGet(() -> {
            User admin = new User();
            admin.setName("Administrator");
            admin.setEmail("admin@cakeshop.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.ADMIN);
            admin.setAddress("123 Baker Street");
            admin.setPhone("+1 202 555 0182");
            return userRepository.save(admin);
        });

        if (cakeRepository.count() == 0) {
            cakeRepository.saveAll(List.of(
                createCake("Classic Chocolate", "Chocolate", BigDecimal.valueOf(35), "Rich chocolate sponge with ganache", "8 inch", "Birthday"),
                createCake("Red Velvet Delight", "Red Velvet", BigDecimal.valueOf(42), "Cream cheese frosting with moist layers", "9 inch", "Anniversary"),
                createCake("Lemon Zest", "Lemon", BigDecimal.valueOf(30), "Tangy lemon curd with buttercream", "7 inch", "Bridal Shower"),
                createCake("Vanilla Strawberry", "Vanilla", BigDecimal.valueOf(38), "Fresh strawberries and whipped cream", "8 inch", "Wedding")
            ));
        }
    }

    private Cake createCake(String name, String flavor, BigDecimal price, String description, String size, String occasion) {
        Cake cake = new Cake();
        cake.setName(name);
        cake.setFlavor(flavor);
        cake.setPrice(price);
        cake.setDescription(description);
        cake.setSize(size);
        cake.setOccasion(occasion);
        cake.setFeatured(true);
        cake.setAvailable(true);
        cake.setImagePath("images/default-cake.png");
        return cake;
    }
}

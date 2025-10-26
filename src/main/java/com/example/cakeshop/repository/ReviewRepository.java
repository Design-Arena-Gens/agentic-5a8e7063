package com.example.cakeshop.repository;

import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCake(Cake cake);
}

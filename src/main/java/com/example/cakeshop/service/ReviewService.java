package com.example.cakeshop.service;

import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.Review;
import com.example.cakeshop.model.User;
import java.util.List;

public interface ReviewService {
    Review addReview(User user, Cake cake, int rating, String comment);
    List<Review> getReviews(Cake cake);
}

package com.example.cakeshop.service.impl;

import com.example.cakeshop.model.Cake;
import com.example.cakeshop.model.Review;
import com.example.cakeshop.model.User;
import com.example.cakeshop.repository.ReviewRepository;
import com.example.cakeshop.service.ReviewService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review addReview(User user, Cake cake, int rating, String comment) {
        Review review = new Review();
        review.setUser(user);
        review.setCake(cake);
        review.setRating(rating);
        review.setComment(comment);
        return reviewRepository.save(review);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviews(Cake cake) {
        return reviewRepository.findByCake(cake);
    }
}

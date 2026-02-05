package com.hotelmanagement.service;

import com.hotelmanagement.entity.Review;

import java.util.List;

public interface ReviewService {
    void saveReview(Review review);
    List<Review> getAllReviews();
    Review getReviewById(int id);
    List<Review> getReviewByRating(int rating);
    Review recentReview();
    void deleteReviewById(int id);
    boolean existsReview(Review review);
    boolean existsByReviewId(int id);
}

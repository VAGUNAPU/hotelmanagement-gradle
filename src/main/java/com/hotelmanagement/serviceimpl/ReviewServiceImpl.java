package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.ReviewService;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.repository.ReviewRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;  // Repository for managing Review entities

    /**
     * Save a Review entity to the database.
     *
     * @param review Review entity to be saved
     */
    @Override
    public void saveReview(Review review) {
        reviewRepository.save(review);  // Save the Review entity
    }

    /**
     * Retrieve all Review entities from the database.
     *
     * @return List of all Review entities
     */
    @Override
    public List<Review> getAllReviews() {
    	List<Review> reviews = reviewRepository.findAll();
        return reviews;  // Retrieve all Review entities
    }

    /**
     * Retrieve a Review entity by its ID.
     *
     * @param id ID of the Review entity to be retrieved
     * @return Review entity with the specified ID, or null if not found
     */
    @Override
    public Review getReviewById(int id) {
        Optional<Review> review = reviewRepository.findById(id);  // Find Review entity by ID
        return review.orElse(null);  // Return Review entity or null if not found
    }

    /**
     * Retrieve Review entities with a specific rating.
     *
     * @param rating Rating to filter the Review entities by
     * @return List of Review entities with the specified rating
     */
    @Override
    public List<Review> getReviewByRating(int rating) {
    	List<Review> reviewsByRating = reviewRepository.getReviewsByRating(rating);
        return reviewsByRating;  // Retrieve Reviews by rating
    }

    /**
     * Retrieve the most recent Review entity.
     *
     * @return Most recent Review entity
     */
    @Override
    public Review recentReview() {
        List<Review> reviews = getAllReviews();  // Get all Review entities
        return reviews.getLast();  // Return the most recent Review
    }

    /**
     * Delete a Review entity by its ID.
     *
     * @param id ID of the Review entity to be deleted
     */
    @Override
    public void deleteReviewById(int id) {
        reviewRepository.deleteById(id);  // Delete Review entity by ID
    }

    /**
     * Check if a Review entity exists in the database with the same rating, comment, review date, and reservation.
     *
     * @param review Review entity to check for existence
     * @return true if the Review exists, false otherwise
     */
    @Override
    public boolean existsReview(Review review) {
        return reviewRepository.existsByRatingAndCommentAndReviewDateAndReservation(
                review.getRating(), review.getComment(), review.getReviewDate(), review.getReservation());  // Check for existence
    }

    /**
     * Check if a Review entity exists in the database by its ID.
     *
     * @param id ID of the Review entity to check for existence
     * @return true if the Review exists, false otherwise
     */
    @Override
    public boolean existsByReviewId(int id) {
        return reviewRepository.existsById(id);  // Check for existence by ID
    }
}

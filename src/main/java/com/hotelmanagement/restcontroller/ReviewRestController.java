package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.Review;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.ReviewService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * REST Controller for handling Review-related operations in the Hotel Management System.
 * This controller provides CRUD operations for managing reviews and their associations.
 *
 * The `Review` entity is linked to the `Reservation` entity via a one-to-one relationship.
 * Each review is associated with a specific reservation, representing the feedback provided
 * by a guest for that reservation. This relationship ensures that each review is correctly
 * linked to its corresponding reservation, facilitating accurate tracking and management of guest
 * feedback.
 *
 * The controller handles requests for creating, retrieving, updating, and deleting reviews,
 * as well as retrieving reviews by rating and the most recent review. It ensures that business rules
 * are enforced for managing reviews and their association with reservations.
 */
@RestController
@RequestMapping("/api")
public class ReviewRestController {

    // Logger instance for logging important events
    private static final Logger logger = LoggerFactory.getLogger(ReviewRestController.class);

    @Autowired
    private ReviewService reviewService;

    /**
     * Endpoint to post a new review.
     *
     * @param review Review object received from the request body.
     * @return Review The created review object.
     * @throws com.hotelmanagement.exception.CustomException If the review already exists.
     */
    @PostMapping("/review/post")
    @Operation(summary = "Post review")
    public Review createReview(@RequestBody Review review) throws CustomException {
        review.setReviewId(0);
        logger.info("Attempting to create a new review: {}", review);

        if (reviewService.existsReview(review)) {
            logger.warn("Review already exists: {}", review);
            throw new CustomException("ADDFAILS", "Review already exists");
        }

        reviewService.saveReview(review);
        logger.info("Review added successfully: {}", review);

        throw new CustomException("POSTSUCCESS", "Review added successfully");
    }

    /**
     * Endpoint to retrieve all reviews.
     *
     * @return List<Review> A list of all reviews.
     * @throws com.hotelmanagement.exception.CustomException If no reviews are found.
     */
    @GetMapping("/review/all")
    @Operation(summary = "Get all reviews")
    public List<Review> getAllReviews() throws CustomException {
        logger.info("Fetching all reviews");
        List<Review> reviews = reviewService.getAllReviews();

        if (reviews.isEmpty()) {
            logger.warn("Review list is empty");
            throw new CustomException("GETALLFAILS", "Review list is empty");
        }

        logger.info("Retrieved {} reviews", reviews.size());
        return reviews;
    }

    /**
     * Endpoint to retrieve a review by its ID.
     *
     * @param review_id The ID of the review to retrieve.
     * @return Review The review with the specified ID.
     * @throws com.hotelmanagement.exception.CustomException If the review is not found.
     */
    @GetMapping("/review/{review_id}")
    @Operation(summary = "Get review by Review id")
    public Review getReview(@PathVariable @ValidId String review_id) throws CustomException {
        int reviewId = Integer.parseInt(review_id);
        logger.info("Fetching review with ID: {}", reviewId);

        Review review = reviewService.getReviewById(reviewId);

        if (review == null) {
            logger.warn("Review not found with ID: {}", reviewId);
            throw new CustomException("GETFAILS", "Review not found");
        }

        logger.info("Review found: {}", review);
        return review;
    }

    /**
     * Endpoint to retrieve reviews by their rating.
     *
     * @param rating The rating of the reviews to retrieve.
     * @return List<Review> A list of reviews with the specified rating.
     * @throws com.hotelmanagement.exception.CustomException If no reviews are found with the specified rating.
     */
    @GetMapping("/reviews/rating/{rating}")
    @Operation(summary = "Get reviews by rating")
    public List<Review> getReviewsByRating(@PathVariable int rating) throws CustomException {
        logger.info("Fetching reviews with rating: {}", rating);
        List<Review> reviews = reviewService.getReviewByRating(rating);

        if (reviews.isEmpty()) {
            logger.warn("No reviews found with rating: {}", rating);
            throw new CustomException("GETALLFAILS", "Review list is empty");
        }

        logger.info("Retrieved {} reviews with rating: {}", reviews.size(), rating);
        return reviews;
    }

    /**
     * Endpoint to retrieve the most recent review.
     *
     * @return Review The most recent review.
     * @throws com.hotelmanagement.exception.CustomException If no recent review is found.
     */
    @GetMapping("/reviews/recent")
    @Operation(summary = "Get recent review")
    public Review getRecentReviews() throws CustomException {
        logger.info("Fetching the most recent review");
        Review review = reviewService.recentReview();

        if (review == null) {
            logger.warn("No recent review found");
            throw new CustomException("GETFAILS", "Review not found");
        }

        logger.info("Most recent review found: {}", review);
        return review;
    }

    /**
     * Endpoint to update a review.
     *
     * @param review_id The ID of the review to update.
     * @param review The updated review object received from the request body.
     * @return Review The updated review object.
     * @throws com.hotelmanagement.exception.CustomException If the review does not exist.
     */
    @PutMapping("/review/update/{review_id}")
    @Operation(summary = "Update review")
    public Review updateReview(@PathVariable @ValidId String review_id, @RequestBody Review review) throws CustomException {
        int reviewId = Integer.parseInt(review_id);
        review.setReviewId(reviewId);
        logger.info("Attempting to update review with ID: {}", reviewId);

        if (!reviewService.existsByReviewId(reviewId)) {
            logger.warn("Review not found with ID: {}", reviewId);
            throw new CustomException("UPDTFAILS", "Review doesn't exist");
        }

        reviewService.saveReview(review);
        logger.info("Review updated successfully: {}", review);

        throw new CustomException("UPDATESUCCESS", "Review updated successfully");
    }

    /**
     * Endpoint to delete a review by its ID.
     *
     * @param review_id The ID of the review to delete.
     * @throws com.hotelmanagement.exception.CustomException If the review does not exist.
     */
    @DeleteMapping("/review/delete/{review_id}")
    @Operation(summary = "Delete review")
    public void deleteReview(@PathVariable @ValidId String review_id) throws CustomException {
        int reviewId = Integer.parseInt(review_id);
        logger.info("Attempting to delete review with ID: {}", reviewId);

        boolean reviewExists = reviewService.existsByReviewId(reviewId);

        if (!reviewExists) {
            logger.warn("Review not found with ID: {}", reviewId);
            throw new CustomException("DLTFAILS", "Review doesn't exist");
        }

        reviewService.deleteReviewById(reviewId);
        logger.info("Review deleted successfully with ID: {}", reviewId);

        throw new CustomException("DELETESUCCESS", "Review deleted successfully");
    }
}
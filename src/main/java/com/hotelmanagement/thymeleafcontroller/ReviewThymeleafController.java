package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.Review;
import com.hotelmanagement.service.ReviewService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling HTTP requests related to review operations.
 * Provides endpoints for listing, viewing details, adding, updating, and deleting reviews.
 */
@Controller
@RequestMapping("/review")
public class ReviewThymeleafController {

    @Autowired
    private ReviewService reviewService;

    /**
     * Handle GET requests to "/review/showallreviews" and return a view displaying a list of all reviews.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing reviews.
     */
    @GetMapping("/showallreviews")
    public String getAllReviews(Model model) {
        // Add list of reviews to the model
        model.addAttribute("reviews", reviewService.getAllReviews());
        // Return view name for listing reviews
        return "review/list-reviews";
    }

    /**
     * Handle GET requests to "/review/showreview" to show details of a specific review.
     *
     * @param model    The model to be used by the view.
     * @param reviewId The ID of the review to display.
     * @return The view name for review detail.
     */
    @GetMapping("/showreview")
    public String getReviewById(Model model, @RequestParam("review_id") int reviewId) {
        // Add review details to the model
        model.addAttribute("review", reviewService.getReviewById(reviewId));
        // Return view name for review detail
        return "review/review-detail";
    }

    /**
     * Handle GET requests to "/review/add" to display the form for adding a new review.
     *
     * @param model The model to be used by the view.
     * @return The view name for adding a review.
     */
    @GetMapping("/add")
    public String add(Model model) {
        // Add an empty Review object to the model
        model.addAttribute("review", new Review());
        // Return view name for the add form
        return "review/review-form";
    }

    /**
     * Handle POST requests to "/review/save" to save a new or updated review.
     *
     * @param review The review to save.
     * @return The redirect URL for the list of reviews.
     */
    @PostMapping("/save")
    public String save(@ModelAttribute("review") Review review) {
        // Save the review
        reviewService.saveReview(review);
        // Redirect to the list of reviews after saving
        return "redirect:/review/showallreviews";
    }

    /**
     * Handle GET requests to "/review/update" to display the form for updating a specific review.
     *
     * @param reviewId The ID of the review to update.
     * @param model    The model to be used by the view.
     * @return The view name for updating a review.
     */
    @GetMapping("/update")
    public String update(@RequestParam("review_id") int reviewId, Model model) {
        // Add review details to the model
        model.addAttribute("review", reviewService.getReviewById(reviewId));
        // Return view name for the update form
        return "review/review-form";
    }

    /**
     * Handle GET requests to "/review/delete" to delete a specific review.
     *
     * @param reviewId The ID of the review to delete.
     * @return The redirect URL for the list of reviews.
     */
    @GetMapping("/delete")
    public String delete(@RequestParam("review_id") int reviewId) {
        // Delete the review by ID
        reviewService.deleteReviewById(reviewId);
        // Redirect to the list of reviews after deletion
        return "redirect:/review/showallreviews";
    }
}

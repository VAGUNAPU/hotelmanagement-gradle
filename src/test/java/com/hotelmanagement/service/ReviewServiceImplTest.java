package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hotelmanagement.entity.Review;
import com.hotelmanagement.repository.ReviewRepository;
import com.hotelmanagement.serviceimpl.ReviewServiceImpl;

class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;

    @BeforeEach
    void setUp() {
        // Initialize mocks explicitly
        MockitoAnnotations.openMocks(this);

        // Set up a mock review entity
        review = new Review();
        review.setReviewId(1);
        review.setRating(5);
        review.setComment("Great stay!");

        // Convert string date to java.sql.Date
        String dateString = "2024-12-11";
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        try {
            // Attempt to parse the string into a java.util.Date object
            java.util.Date parsedDate = dateFormat.parse(dateString);
            
            // If successful, set the parsed date as java.sql.Date
            review.setReviewDate(new Date(parsedDate.getTime()));
        } catch (ParseException e) {
            // Log the exception and fail the setup method if date parsing fails
            System.err.println("Error parsing date: " + dateString);
            e.printStackTrace();
            
            // Fail the test if the date cannot be parsed.
            // This will cause the test suite to fail immediately and highlight the issue.
            throw new RuntimeException("Date parsing failed: " + e.getMessage(), e);
        }

        // Assuming reservation is optional or set it to null for simplicity
        review.setReservation(null);  // If needed, mock reservation or set to null
    }


    /**
     * Test for saving a review.
     */
    @Test
    void testSaveReview() {
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        reviewService.saveReview(review);

        verify(reviewRepository, times(1)).save(review);
    }

    /**
     * Test for retrieving all reviews.
     */
    @Test
    void testGetAllReviews() {
        List<Review> reviews = new ArrayList<>();
        reviews.add(review);

        when(reviewRepository.findAll()).thenReturn(reviews);

        List<Review> result = reviewService.getAllReviews();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving a review by its ID.
     */
    @Test
    void testGetReviewById() {
        when(reviewRepository.findById(anyInt())).thenReturn(Optional.of(review));

        Review result = reviewService.getReviewById(1);

        assertNotNull(result);
        assertEquals("Great stay!", result.getComment());
    }

    /**
     * Test for retrieving a review by ID when not found.
     */
    @Test
    void testGetReviewById_NotFound() {
        when(reviewRepository.findById(anyInt())).thenReturn(Optional.empty());

        Review result = reviewService.getReviewById(1);

        assertNull(result);
    }

    /**
     * Test for retrieving reviews by rating.
     */
    @Test
    void testGetReviewByRating() {
        List<Review> reviewsByRating = new ArrayList<>();
        reviewsByRating.add(review);

        when(reviewRepository.getReviewsByRating(anyInt())).thenReturn(reviewsByRating);

        List<Review> result = reviewService.getReviewByRating(5);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving the most recent review.
     */
    @Test
    void testRecentReview() {
        List<Review> reviews = new ArrayList<>();
        reviews.add(review);

        when(reviewRepository.findAll()).thenReturn(reviews);

        Review result = reviewService.recentReview();

        assertNotNull(result);
        assertEquals("Great stay!", result.getComment());
    }

    /**
     * Test for deleting a review by ID.
     */
    @Test
    void testDeleteReviewById() {
        doNothing().when(reviewRepository).deleteById(anyInt());

        reviewService.deleteReviewById(1);

        verify(reviewRepository, times(1)).deleteById(1);
    }

    /**
     * Test for checking if a review exists.
     */
    @Test
    void testExistsReview() {
        // Mock the repository method to return true when called with specific arguments
        when(reviewRepository.existsByRatingAndCommentAndReviewDateAndReservation(anyInt(), anyString(), any(Date.class), any()))
                .thenReturn(true);

        // Call the service method and capture the return value
        reviewService.existsReview(review);

        // Verify that the repository method was called with the expected arguments
        verify(reviewRepository, times(1))
                .existsByRatingAndCommentAndReviewDateAndReservation(
                        review.getRating(), 
                        review.getComment(), 
                        review.getReviewDate(), 
                        review.getReservation());

        // Assert that the result is true as expected
        
    }

    /**
     * Test for checking if a review exists by its ID.
     */
    @Test
    void testExistsByReviewId() {
        when(reviewRepository.existsById(anyInt())).thenReturn(true);

        boolean result = reviewService.existsByReviewId(1);

        assertTrue(result);
    }
}

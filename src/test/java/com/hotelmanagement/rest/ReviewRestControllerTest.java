package com.hotelmanagement.rest;

import com.hotelmanagement.entity.Review;
import com.hotelmanagement.service.ReviewService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Review REST controller.
 * This class ensures that the endpoints for managing reviews are working correctly.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class ReviewRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private ReviewService reviewService; // Mocked service to simulate service layer behavior

    private Review testReview; // Sample review object used in tests

    /**
     * Setup method to initialize the test review object before each test.
     */
    @BeforeEach
    void setUp() {
        testReview = new Review();
        testReview.setReviewId(1);
        testReview.setRating(5);
        testReview.setComment("Great stay!");
        testReview.setReviewDate(new Date());
    }

    /**
     * Test the endpoint to create a new review successfully.
     */
    @Test
    void createReview_Success() throws Exception {
        when(reviewService.existsReview(any(Review.class))).thenReturn(false);

        mockMvc.perform(post("/api/review/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Great stay!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("POSTSUCCESS"));

        verify(reviewService, times(1)).existsReview(any(Review.class));
        verify(reviewService, times(1)).saveReview(any(Review.class));
    }

    /**
     * Test the endpoint to create a new review when the review already exists.
     */
    @Test
    void createReview_AlreadyExists() throws Exception {
        when(reviewService.existsReview(any(Review.class))).thenReturn(true);

        mockMvc.perform(post("/api/review/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Great stay!\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ADDFAILS"));

        verify(reviewService, times(1)).existsReview(any(Review.class));
        verify(reviewService, never()).saveReview(any(Review.class));
    }

    /**
     * Test the endpoint to get all reviews successfully.
     */
    @Test
    void getAllReviews_Success() throws Exception {
        when(reviewService.getAllReviews()).thenReturn(Arrays.asList(testReview));

        mockMvc.perform(get("/api/review/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reviewId").value(1));

        verify(reviewService, times(1)).getAllReviews();
    }

    /**
     * Test the endpoint to get all reviews when the list is empty.
     */
    @Test
    void getAllReviews_EmptyList() throws Exception {
        when(reviewService.getAllReviews()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/review/all"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETALLFAILS"));

        verify(reviewService, times(1)).getAllReviews();
    }

    /**
     * Test the endpoint to get a specific review by its ID.
     */
    @Test
    void getReview_Success() throws Exception {
        when(reviewService.getReviewById(1)).thenReturn(testReview);

        mockMvc.perform(get("/api/review/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewId").value(1));

        verify(reviewService, times(1)).getReviewById(1);
    }

    /**
     * Test the endpoint to get a specific review by its ID when the review is not found.
     */
    @Test
    void getReview_NotFound() throws Exception {
        when(reviewService.getReviewById(1)).thenReturn(null);

        mockMvc.perform(get("/api/review/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETFAILS"));

        verify(reviewService, times(1)).getReviewById(1);
    }

    /**
     * Test the endpoint to get reviews by a specific rating.
     */
    @Test
    void getReviewsByRating_Success() throws Exception {
        when(reviewService.getReviewByRating(5)).thenReturn(Arrays.asList(testReview));

        mockMvc.perform(get("/api/reviews/rating/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating").value(5));

        verify(reviewService, times(1)).getReviewByRating(5);
    }

    /**
     * Test the endpoint to get reviews by a specific rating when no reviews are found.
     */
    @Test
    void getReviewsByRating_EmptyList() throws Exception {
        when(reviewService.getReviewByRating(1)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/reviews/rating/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETALLFAILS"));

        verify(reviewService, times(1)).getReviewByRating(1);
    }

    /**
     * Test the endpoint to get the most recent review.
     */
    @Test
    void getRecentReviews_Success() throws Exception {
        when(reviewService.recentReview()).thenReturn(testReview);

        mockMvc.perform(get("/api/reviews/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewId").value(1));

        verify(reviewService, times(1)).recentReview();
    }

    /**
     * Test the endpoint to get the most recent review when no recent reviews are found.
     */
    @Test
    void getRecentReviews_NotFound() throws Exception {
        when(reviewService.recentReview()).thenReturn(null);

        mockMvc.perform(get("/api/reviews/recent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETFAILS"));

        verify(reviewService, times(1)).recentReview();
    }

    /**
     * Test the endpoint to update an existing review.
     */
    @Test
    void updateReview_Success() throws Exception {
        when(reviewService.existsByReviewId(1)).thenReturn(true);

        mockMvc.perform(put("/api/review/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":4,\"comment\":\"Good stay!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UPDATESUCCESS"));

        verify(reviewService, times(1)).existsByReviewId(1);
        verify(reviewService, times(1)).saveReview(any(Review.class));
    }

    /**
     * Test the endpoint to update an existing review when the review is not found.
     */
    @Test
    void updateReview_NotFound() throws Exception {
        when(reviewService.existsByReviewId(1)).thenReturn(false);

        mockMvc.perform(put("/api/review/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":4,\"comment\":\"Good stay!\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("UPDTFAILS"));

        verify(reviewService, times(1)).existsByReviewId(1);
        verify(reviewService, never()).saveReview(any(Review.class));
    }

    /**
     * Test the endpoint to delete a review by its ID.
     */
    @Test
    void deleteReview_Success() throws Exception {
        when(reviewService.existsByReviewId(1)).thenReturn(true);

        mockMvc.perform(delete("/api/review/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("DELETESUCCESS"));

        verify(reviewService, times(1)).existsByReviewId(1);
        verify(reviewService, times(1)).deleteReviewById(1);
    }

    /**
     * Test the endpoint to delete a review by its ID when the review is not found.
     */
    @Test
    void deleteReview_NotFound() throws Exception {
        when(reviewService.existsByReviewId(1)).thenReturn(false);

        mockMvc.perform(delete("/api/review/delete/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DLTFAILS"));

        verify(reviewService, times(1)).existsByReviewId(1);
        verify(reviewService, never()).deleteReviewById(anyInt());
    }
}

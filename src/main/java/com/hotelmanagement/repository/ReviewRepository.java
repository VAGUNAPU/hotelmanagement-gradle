package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for performing CRUD operations on Review entities.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    /**
     * Find reviews with the specified rating.
     *
     * @param rating The rating to search for.
     * @return A list of reviews with the specified rating.
     */
    List<Review> getReviewsByRating(int rating);

    /**
     * Check if a review with the given rating, comment, review date, and reservation exists.
     *
     * @param rating      The rating of the review.
     * @param comment     The comment of the review.
     * @param reviewDate  The date of the review.
     * @param reservation The associated reservation.
     * @return true if a review with the given details exists, false otherwise.
     */
    boolean existsByRatingAndCommentAndReviewDateAndReservation(float rating, String comment, Date reviewDate, Reservation reservation);
}

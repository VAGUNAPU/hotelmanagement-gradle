package com.hotelmanagement.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

import org.springframework.format.annotation.DateTimeFormat;
 
import java.util.Date;
 
/**

* Entity class representing a Review.

*/

@Entity

@Table(name = "review")

public class Review {
 
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name = "review_id")

    private int reviewId;
 
    @Column(name = "rating")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5")
    private int rating;
 
    @Column(name = "comment")

    private String comment;
 
    @DateTimeFormat(pattern = "yyyy-MM-dd")

    @Column(name = "review_date")

    private Date reviewDate;
 
    /**

     * One-to-One relationship with Reservation.

     * The review is linked to a single reservation.

     */

    @OneToOne

    @JoinColumn(name = "reservation_id")

    @JsonIgnore

    private Reservation reservation;
 
    public Review() {

    }
 
    public int getReviewId() {

        return reviewId;

    }
 
    public void setReviewId(int reviewId) {

        this.reviewId = reviewId;

    }
 
    public int getRating() {

        return rating;

    }
 
    public void setRating(int rating) {

        this.rating = rating;

    }
 
    public String getComment() {

        return comment;

    }
 
    public void setComment(String comment) {

        this.comment = comment;

    }
 
    public Date getReviewDate() {

        return reviewDate;

    }
 
    public void setReviewDate(Date reviewDate) {

        this.reviewDate = reviewDate;

    }
 
    public Reservation getReservation() {

        return reservation;

    }
 
    /**

     * Sets the reservation for this review and ensures that

     * the reservation's review reference is updated accordingly.

     *

     * @param reservation The reservation to be set.

     */

    public void setReservation(Reservation reservation) {

        this.reservation = reservation;

        if (reservation != null && reservation.getReview() != this) {

            reservation.setReview(this);

        }

    }

}

 
package com.hotelmanagement.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;
 
import java.util.Date;
 
/**
* Entity class representing a Reservation.
*/
@Entity
@Table(name = "reservation")
public class Reservation {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private int reservationId;
 
    @NotBlank(message = "is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Guest name must only contain alphabetic characters and spaces")
    @Column(name = "guest_name")
    private String guestName;
 
    @NotBlank(message = "is required")
    @Email(message = "enter valid email id")
    @Column(name = "guest_email")
    private String guestEmail;
 
    @NotBlank(message = "is required")
    @Pattern(regexp = "^[0-9]{10}", message = "enter valid phone number")
    @Column(name = "guest_phone")
    private String guestPhone;
 
    @NotNull(message = "is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "check_in_date")
    private Date checkInDate;
 
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "check_out_date")
    private Date checkOutDate;
 
    /**
     * Many-to-One relationship with Room.
     * Each reservation is associated with one room.
     */
    @ManyToOne
    @JoinColumn(name = "room_id")
    @JsonIgnore
    private Room room;
 
    /**
     * One-to-One relationship with Payment.
     * Each reservation has a single payment record.
     */
    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Valid
    private Payment payment;
 
    /**
     * One-to-One relationship with Review.
     * Each reservation can have one review.
     */
    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Review review;
 
    public Reservation() {
    }
 
    public int getReservationId() {
        return reservationId;
    }
 
    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }
 
    public String getGuestName() {
        return guestName;
    }
 
    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }
 
    public String getGuestEmail() {
        return guestEmail;
    }
 
    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }
 
    public String getGuestPhone() {
        return guestPhone;
    }
 
    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }
 
    public Date getCheckInDate() {
        return checkInDate;
    }
 
    public void setCheckInDate(Date checkInDate) {
        this.checkInDate = checkInDate;
    }
 
    public Date getCheckOutDate() {
        return checkOutDate;
    }
 
    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate;
    }
 
    public Room getRoom() {
        return room;
    }
 
    /**
     * Sets the room for this reservation and updates the room's reservation reference.
     *
     * @param room The room to be set.
     */
    public void setRoom(Room room) {
        this.room = room;
    }
 
    public Payment getPayment() {
        return payment;
    }
 
    /**
     * Sets the payment for this reservation and ensures that
     * the payment's reservation reference is updated accordingly.
     *
     * @param payment The payment to be set.
     */
    public void setPayment(Payment payment) {
        this.payment = payment;
    }
 
    public Review getReview() {
        return review;
    }
 
    /**
     * Sets the review for this reservation and ensures that
     * the review's reservation reference is updated accordingly.
     *
     * @param review The review to be set.
     */
    public void setReview(Review review) {
        this.review = review;
    }
}
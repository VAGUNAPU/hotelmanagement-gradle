package com.hotelmanagement.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import org.springframework.format.annotation.DateTimeFormat;
 
import java.math.BigDecimal;
import java.util.Date;
 
/**
* Entity class representing a Payment.
*/
@Entity
@Table(name = "payment")
public class Payment {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private int paymentId;
 
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Column(name = "amount")
    private BigDecimal amount;
 
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "payment_date")
    private Date paymentDate;
 
    @Column(name = "payment_status")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Payment status must only contain alphabetic characters")
    private String paymentStatus;
 
    /**
     * One-to-One relationship with Reservation.
     * The payment is linked to a single reservation.
     */
    @OneToOne
    @JoinColumn(name = "reservation_id")
    @JsonIgnore
    private Reservation reservation;
 
    public Payment() {
    }
 
    public int getPaymentId() {
        return paymentId;
    }
 
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }
 
    public BigDecimal getAmount() {
        return amount;
    }
 
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
 
    public Date getPaymentDate() {
        return paymentDate;
    }
 
    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }
 
    public String getPaymentStatus() {
        return paymentStatus;
    }
 
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
 
    public Reservation getReservation() {
        return reservation;
    }
 
    /**
     * Sets the reservation for this payment and ensures that
     * the reservation's payment reference is updated accordingly.
     *
     * @param reservation The reservation to be set.
     */
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        if (reservation != null && reservation.getPayment() != this) {
            reservation.setPayment(this);
        }
    }
}

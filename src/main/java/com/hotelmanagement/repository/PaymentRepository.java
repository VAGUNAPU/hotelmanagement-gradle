package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Repository interface for performing CRUD operations on Payment entities.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    /**
     * Find payments with a specific status.
     *
     * @param status The status of the payments to find.
     * @return A list of payments with the specified status.
     */
    List<Payment> findByPaymentStatus(String status);

    /**
     * Check if a payment with the given amount, payment date, and reservation exists.
     *
     * @param amount      The amount of the payment.
     * @param paymentDate The date of the payment.
     * @param reservation The associated reservation.
     * @return true if a payment with the given details exists, false otherwise.
     */
    boolean existsByAmountAndPaymentDateAndReservation(BigDecimal amount, Date paymentDate, Reservation reservation);

    /**
     * Count the number of payments with a specific status.
     *
     * @param status The status of the payments to count.
     * @return The number of payments with the specified status.
     */
    int countByPaymentStatus(String status);
}

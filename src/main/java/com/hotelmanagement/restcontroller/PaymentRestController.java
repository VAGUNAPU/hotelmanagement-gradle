package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.PaymentService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST Controller for handling Payment-related operations in the Hotel Management System.
 * This controller provides CRUD operations for managing payments and their associations.
 *
 * The `Payment` entity is linked to the `Reservation` entity via a one-to-one relationship.
 * Each payment is associated with a specific reservation, representing the financial transaction
 * for that reservation. This relationship ensures that payments are correctly linked to their
 * corresponding reservations, facilitating accurate tracking and management of financial transactions.
 *
 * The controller handles requests for creating, retrieving, updating, and deleting payments,
 * as well as calculating the total revenue from all payments. It ensures that business rules
 * are enforced for managing payments and their association with reservations.
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentRestController {

    // Logger instance for logging events in the controller
    private static final Logger logger = LoggerFactory.getLogger(PaymentRestController.class);

    @Autowired
    private PaymentService paymentService;

    /**
     * Endpoint to retrieve all payments.
     *
     * @return List of all payments.
     * @throws com.hotelmanagement.exception.CustomException If no payments are found.
     */
    @GetMapping("/all")
    @Operation(summary = "Get all payments")
    public List<Payment> getAllPayments() throws CustomException {
        logger.info("Fetching all payments");
        List<Payment> payments = paymentService.getAll();

        if (payments.isEmpty()) {
            logger.warn("Payment list is empty");
            throw new CustomException("GETALLFAILS", "Payment list is empty");
        }

        logger.info("Retrieved {} payments", payments.size());
        return payments;
    }

    /**
     * Endpoint to retrieve a payment by its ID.
     *
     * @param paymentId The ID of the payment to retrieve.
     * @return The payment with the specified ID.
     * @throws com.hotelmanagement.exception.CustomException If the payment is not found.
     */
    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment by Payment id")
    public Payment getPaymentById(@PathVariable @ValidId String paymentId) throws CustomException {
        logger.info("Fetching payment with ID: {}", paymentId);
        Payment payment = paymentService.getPaymentById(Integer.parseInt(paymentId));

        if (payment == null) {
            logger.warn("Payment not found with ID: {}", paymentId);
            throw new CustomException("GETFAILS", "Payment doesn't exist");
        }

        logger.info("Payment found: {}", payment);
        return payment;
    }

    /**
     * Endpoint to retrieve payments by their status.
     *
     * @param status The status of the payments to retrieve.
     * @return List of payments with the specified status.
     * @throws com.hotelmanagement.exception.CustomException If no payments are found with the specified status.
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get Payment by status")
    public List<Payment> getPaymentsByStatus(@PathVariable String status) throws CustomException {
        logger.info("Fetching payments with status: {}", status);
        List<Payment> payments = paymentService.getPaymentByStatus(status);

        if (payments.isEmpty()) {
            logger.warn("No payments found with status: {}", status);
            throw new CustomException("GETALLFAILS", "Payment list is empty");
        }

        logger.info("Retrieved {} payments with status: {}", payments.size(), status);
        return payments;
    }

    /**
     * Endpoint to retrieve the total revenue from all payments.
     *
     * @return The total revenue as a BigDecimal.
     */
    @GetMapping("/total-revenue")
    @Operation(summary = "Get total revenue")
    public BigDecimal getTotalRevenue(Payment payment) {
        logger.info("Calculating total revenue from all payments");
        return paymentService.totalRevenue(payment);
    }

    /**
     * Endpoint to post a new payment.
     *
     * @param payment The payment object received from the request body.
     * @return The created payment object.
     * @throws com.hotelmanagement.exception.CustomException If the payment already exists.
     */
    @PostMapping("/post")
    @Operation(summary = "Post payment")
    public Payment postPayment(@RequestBody Payment payment) throws CustomException {
        payment.setPaymentId(0);
        logger.info("Attempting to create a new payment: {}", payment);

        if (paymentService.existsPayment(payment)) {
            logger.warn("Payment already exists: {}", payment);
            throw new CustomException("ADDFAILS", "Payment already exists");
        }

        paymentService.savePayment(payment);
        logger.info("Payment added successfully: {}", payment);

        throw new CustomException("POSTSUCCESS", "Payment added successfully");
    }

    /**
     * Endpoint to delete a payment by its ID.
     *
     * @param payment_id The ID of the payment to delete.
     * @throws com.hotelmanagement.exception.CustomException If the payment does not exist.
     */
    @DeleteMapping("/{payment_id}")
    @Operation(summary = "Delete payment")
    public void deletePaymentById(@PathVariable @ValidId String payment_id) throws CustomException {
        int paymentId = Integer.parseInt(payment_id);
        logger.info("Attempting to delete payment with ID: {}", paymentId);

        Payment payment = paymentService.getPaymentById(paymentId);
        if (payment == null) {
            logger.warn("Payment not found with ID: {}", paymentId);
            throw new CustomException("DLTFAILS", "Payment doesn't exist");
        }

        paymentService.deleteById(paymentId);
        logger.info("Payment deleted successfully with ID: {}", paymentId);

        throw new CustomException("DELETESUCCESS", "Payment deleted successfully");
    }
}
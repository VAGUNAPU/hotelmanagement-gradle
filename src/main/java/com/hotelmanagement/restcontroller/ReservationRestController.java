package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.ReservationService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * REST Controller for handling Reservation-related operations in the Hotel Management System.
 * This controller manages CRUD operations for reservations and includes endpoints for various
 * reservation-related functionalities.
 *
 * The `Reservation` entity represents a booking made by a guest for a specific room in a hotel.
 * It is connected to other entities as follows:
 *
 * - **Room**: Each reservation is associated with a specific room. This is represented by a
 *   one-to-one relationship where each reservation is linked to one room.
 * - **Payment**: Each reservation may have an associated payment. This is represented by a
 *   one-to-one relationship where each reservation is linked to one payment.
 * - **Review**: Each reservation can be associated with a review. This is represented by a
 *   one-to-one relationship where each reservation may have one review.
 *
 * Each endpoint handles potential errors by throwing a `CustomResponse` exception with appropriate
 * error codes and messages.
 */
@RestController
@RequestMapping("/api")
public class ReservationRestController {

    // Logger instance for logging events in the controller
    private static final Logger logger = LoggerFactory.getLogger(ReservationRestController.class);

    @Autowired
    private ReservationService reservationService;

    /**
     * Endpoint to retrieve all reservations.
     *
     * @return List of all reservations.
     * @throws com.hotelmanagement.exception.CustomException If no reservations are found.
     */
    @GetMapping("/reservation/all")
    @Operation(summary = "Get all reservations")
    public List<Reservation> getAllReservations() throws CustomException {
        logger.info("Fetching all reservations");
        List<Reservation> reservations = reservationService.getAllReservations();

        if (reservations.isEmpty()) {
            logger.warn("Reservation list is empty");
            throw new CustomException("GETALLFAILS", "Reservation list is empty");
        }

        logger.info("Retrieved {} reservations", reservations.size());
        return reservations;
    }

    /**
     * Endpoint to retrieve a reservation by its ID.
     *
     * @param reservation_id The ID of the reservation to retrieve.
     * @return The reservation with the specified ID.
     * @throws com.hotelmanagement.exception.CustomException If the reservation is not found.
     */
    @GetMapping("/reservation/{reservation_id}")
    @Operation(summary = "Get reservation by Reservation id")
    public Reservation getReservation(@PathVariable @ValidId String reservation_id) throws CustomException {
        logger.info("Fetching reservation with ID: {}", reservation_id);
        Reservation reservation = reservationService.getReservationById(Integer.parseInt(reservation_id));

        if (reservation == null) {
            logger.warn("Reservation not found with ID: {}", reservation_id);
            throw new CustomException("GETFAILS", "Reservation doesn't exist");
        }

        logger.info("Reservation found: {}", reservation);
        return reservation;
    }

    /**
     * Endpoint to retrieve reservations within a date range.
     *
     * @param startDate The start date of the range.
     * @param endDate The end date of the range.
     * @return List of reservations within the specified date range.
     */
    @GetMapping("/reservations/date-range")
    @Operation(summary = "Get reservations by Date range (yyyy-MM-DD format)")
    public List<Reservation> getReservationsByDateRange(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate) {
        logger.info("Fetching reservations from {} to {}", startDate, endDate);
        return reservationService.getReservationByDate(startDate, endDate);
    }

    /**
     * Endpoint to post a new reservation.
     *
     * @param reservation The reservation object received from the request body.
     * @return The created reservation object.
     * @throws com.hotelmanagement.exception.CustomException If the reservation already exists.
     */
    @PostMapping("/reservation/post")
    @Operation(summary = "Post reservation")
    public Reservation postReservation(@RequestBody Reservation reservation) throws CustomException {
        reservation.setReservationId(0);
        logger.info("Attempting to create a new reservation: {}", reservation);

        if (reservationService.existsReservation(reservation)) {
            logger.warn("Reservation already exists: {}", reservation);
            throw new CustomException("ADDFAILS", "Reservation already exists");
        }

        reservationService.saveReservation(reservation);
        logger.info("Reservation added successfully: {}", reservation);

        throw new CustomException("POSTSUCCESS", "Reservation added successfully");
    }

    /**
     * Endpoint to update an existing reservation.
     *
     * @param reservation_id The ID of the reservation to update.
     * @param reservation The updated reservation object received from the request body.
     * @return The updated reservation object.
     * @throws com.hotelmanagement.exception.CustomException If the reservation does not exist.
     */
    @PutMapping("/reservation/update/{reservation_id}")
    @Operation(summary = "Update reservation")
    public Reservation updateReservation(@PathVariable @ValidId String reservation_id, @RequestBody Reservation reservation) throws CustomException {
        int reservationId = Integer.parseInt(reservation_id);
        reservation.setReservationId(reservationId);
        logger.info("Attempting to update reservation with ID: {}", reservationId);

        if (!reservationService.existsByReservationId(reservationId)) {
            logger.warn("Reservation not found with ID: {}", reservationId);
            throw new CustomException("UPDTFAILS", "Reservation doesn't exist");
        }

        reservationService.saveReservation(reservation);
        logger.info("Reservation updated successfully: {}", reservation);

        throw new CustomException("UPDATESUCCESS", "Reservation updated successfully");
    }

    /**
     * Endpoint to delete a reservation by its ID.
     *
     * @param reservation_id The ID of the reservation to delete.
     * @throws com.hotelmanagement.exception.CustomException If the reservation does not exist.
     */
    @DeleteMapping("/reservation/delete/{reservation_id}")
    @Operation(summary = "Delete reservation")
    public void deleteReservation(@PathVariable @ValidId String reservation_id) throws CustomException {
        int reservationId = Integer.parseInt(reservation_id);
        logger.info("Attempting to delete reservation with ID: {}", reservationId);

        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation == null) {
            logger.warn("Reservation not found with ID: {}", reservationId);
            throw new CustomException("DLTFAILS", "Reservation doesn't exist");
        }

        reservationService.deleteReservationById(reservationId);
        logger.info("Reservation deleted successfully with ID: {}", reservationId);

        throw new CustomException("DELETESUCCESS", "Reservation deleted successfully");
    }
}
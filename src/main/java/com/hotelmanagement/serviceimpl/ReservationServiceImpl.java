package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.ReservationService;
import com.hotelmanagement.entity.*;
import com.hotelmanagement.repository.PaymentRepository;
import com.hotelmanagement.repository.ReservationRepository;
import com.hotelmanagement.repository.ReviewRepository;
import com.hotelmanagement.repository.RoomRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class ReservationServiceImpl implements ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;  // Repository for managing Reservation entities
    @Autowired
    private RoomRepository roomRepository;  // Repository for managing Room entities
    @Autowired
    private PaymentRepository paymentRepository;  // Repository for managing Payment entities
    @Autowired
    private ReviewRepository reviewRepository;  // Repository for managing Review entities

    /**
     * Save a Reservation entity to the database.
     *
     * @param reservation Reservation entity to be saved
     */
    @Override
    public void saveReservation(Reservation reservation) {
        reservationRepository.save(reservation);  // Save the Reservation entity
    }

    /**
     * Retrieve all Reservation entities from the database.
     *
     * @return List of all Reservation entities
     */
    @Override
    public List<Reservation> getAllReservations() {
    	List<Reservation> reservations = reservationRepository.findAll();
        return reservations;  // Retrieve all Reservation entities
    }

    /**
     * Retrieve a Reservation entity by its ID.
     *
     * @param id ID of the Reservation entity to be retrieved
     * @return Reservation entity with the specified ID, or null if not found
     */
    @Override
    public Reservation getReservationById(int id) {
        Optional<Reservation> reservation = reservationRepository.findById(id);  // Find Reservation entity by ID
        return reservation.orElse(null);  // Return Reservation entity or null if not found
    }

    /**
     * Retrieve Reservation entities between the specified start and end dates.
     *
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of Reservation entities within the specified date range
     */
    @Override
    public List<Reservation> getReservationByDate(String startDate, String endDate) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date newStartDate = formatter.parse(startDate);  // Parse start date
            Date newEndDate = formatter.parse(endDate);  // Parse end date
            return reservationRepository.findByCheckInDateBetween(newStartDate, newEndDate);  // Retrieve Reservations within date range
        } catch (ParseException e) {
            return null;  // Return null if date parsing fails
        }
    }

    /**
     * Delete a Reservation entity by its ID.
     *
     * @param id ID of the Reservation entity to be deleted
     */
    @Override
    public void deleteReservationById(int id) {
        reservationRepository.deleteById(id);  // Delete Reservation entity by ID
    }

    /**
     * Check if a Reservation entity exists in the database with the same guest details and check-in/check-out dates.
     *
     * @param reservation Reservation entity to check for existence
     * @return true if the Reservation exists, false otherwise
     */
    @Override
    public boolean existsReservation(Reservation reservation) {
        return reservationRepository.existsByGuestNameAndGuestEmailAndGuestPhoneAndCheckInDateAndCheckOutDate(
                reservation.getGuestName(), reservation.getGuestEmail(), reservation.getGuestPhone(),
                reservation.getCheckInDate(), reservation.getCheckOutDate());  // Check for existence
    }

    /**
     * Check if a Reservation entity exists in the database by its ID.
     *
     * @param id ID of the Reservation entity to check for existence
     * @return true if the Reservation exists, false otherwise
     */
    @Override
    public boolean existsByReservationId(int id) {
        return reservationRepository.existsById(id);  // Check for existence by ID
    }

    /**
     * Prepare a Reservation entity for saving by setting associated Payment, Review, and Room entities.
     *
     * @param reservation Reservation entity to be prepared
     * @param paymentId ID of the associated Payment entity
     * @param reviewId ID of the associated Review entity
     * @return Prepared Reservation entity
     */
    //For Reservation Controller(Frontend)
    @Override
    public Reservation prepareReservationForSave(Reservation reservation, int paymentId, int reviewId) {
        if (reservation.getPayment() != null) {
            Payment payment = paymentRepository.findById(paymentId).orElse(new Payment());  // Find or create Payment entity
            payment.setAmount(reservation.getPayment().getAmount());
            payment.setPaymentDate(reservation.getPayment().getPaymentDate());
            payment.setPaymentStatus(reservation.getPayment().getPaymentStatus());
            payment.setReservation(reservation);
            reservation.setPayment(payment);  // Associate Payment with Reservation
        }

        if (reservation.getReview() != null) {
            Review review = reviewRepository.findById(reviewId).orElse(new Review());  // Find or create Review entity
            review.setRating(reservation.getReview().getRating());
            review.setComment(reservation.getReview().getComment());
            review.setReviewDate(reservation.getReview().getReviewDate());
            review.setReservation(reservation);
            reservation.setReview(review);  // Associate Review with Reservation
        }

        if (reservation.getRoom() != null && reservation.getRoom().getRoomId() != 0) {
            Room room = roomRepository.findById(reservation.getRoom().getRoomId()).orElse(null);  // Find Room entity
            reservation.setRoom(room);  // Associate Room with Reservation
        }

        return reservation;  // Return prepared Reservation entity
    }

    /**
     * Retrieve all Room entities from the database.
     *
     * @return List of all Room entities
     */
    //For Reservation Controller(Frontend)
    @Override
    public List<Room> getAllRooms() {
    	List<Room> rooms = roomRepository.findAll();
        return rooms;  // Retrieve all Room entities
    }

    /**
     * Retrieve a map of Room IDs to Hotel names based on amenities.
     *
     * @return Map of Room IDs to sets of Hotel names
     */
    //For Reservation Controller(Frontend)
    @Override
    public Map<Integer, Set<String>> getHotelNamesByRoomId() {
        List<Room> rooms = getAllRooms();  // Get all Room entities
        Map<Integer, Set<String>> roomHotelNamesMap = new HashMap<>();
        for (Room room : rooms) {
            Set<String> hotelNames = getHotelNameByRoom(room);  // Get Hotel names for each Room
            roomHotelNamesMap.put(room.getRoomId(), hotelNames);  // Map Room ID to Hotel names
        }
        return roomHotelNamesMap;  // Return the map
    }

    /**
     * Retrieve a Room entity associated with a specific Reservation ID.
     *
     * @param id ID of the Reservation entity
     * @return Room entity associated with the Reservation, or null if not found
     */
    public Room getRoomByReservationId(int id) {
    	Room roomByReservationId = reservationRepository.findById(id).map(Reservation::getRoom).orElse(null);
        return roomByReservationId;  // Get Room from Reservation
    }

    /**
     * Retrieve a set of Hotel names associated with a Room entity based on its amenities.
     *
     * @param room Room entity to retrieve Hotel names for
     * @return Set of Hotel names associated with the Room
     */
    private Set<String> getHotelNameByRoom(Room room) {
        Set<String> hotelNames = new HashSet<>();
        for (Amenity amenity : room.getAmenities()) {
            for (Hotel hotel : amenity.getHotels()) {
                hotelNames.add(hotel.getName());  // Add Hotel name to the set
            }
        }
        return hotelNames;  // Return set of Hotel names
    }

    /**
     * Retrieve Hotel names associated with a specific Reservation ID.
     *
     * @param reservationId ID of the Reservation entity
     * @return Set of Hotel names associated with the Reservation's Room
     */
    //For Reservation Controller(Frontend)
    @Override
    public Set<String> getHotelsByReservationId(int reservationId) {
        Room room = getRoomByReservationId(reservationId);  // Get Room from Reservation
        return getHotelNameByRoom(room);  // Get Hotel names for the Room
    }

    /**
     * Search for Reservation entities based on guest name or reservation ID.
     *
     * @param searchCriteria Criteria to search for (guest name or reservation ID)
     * @return List of matching Reservation entities
     */
    //For Reservation Controller(Frontend)
    @Override
    public List<Reservation> searchReservations(String searchCriteria) {
        if (searchCriteria.matches("\\d+")) {
            int reservationId = Integer.parseInt(searchCriteria);  // Parse reservation ID
            return List.of(Objects.requireNonNull(reservationRepository.findById(reservationId).orElse(null)));  // Return Reservation by ID
        } else {
            return reservationRepository.findByGuestNameContainingIgnoreCase(searchCriteria);  // Search by guest name
        }
    }

    /**
     * Search for Reservation entities based on room number.
     *
     * @param roomNumber Room number to search for
     * @return List of Reservation entities associated with the specified room number
     */
    //For Reservation Controller(Frontend)
    @Override
    public List<Reservation> searchByRoomNumber(int roomNumber) {
    	List<Reservation> searchReservationByRoomNumber = reservationRepository.findByRoomRoomNumber(roomNumber);
        return searchReservationByRoomNumber;  // Search by room number
    }
}

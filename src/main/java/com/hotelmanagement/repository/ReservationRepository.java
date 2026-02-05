package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for performing CRUD operations on Reservation entities.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    /**
     * Find reservations where the check-in date is between the specified start and end dates.
     * @param startDate The start date of the range.
     * @param endDate   The end date of the range.
     * @return A list of reservations within the specified date range.
     */
    List<Reservation> findByCheckInDateBetween(Date startDate, Date endDate);

    /**
     * Check if a reservation with the given guest details and check-in/check-out dates exists.
     *
     * @param guestName    The name of the guest.
     * @param guestEmail   The email of the guest.
     * @param guestPhone   The phone number of the guest.
     * @param checkInDate  The check-in date of the reservation.
     * @param checkOutDate The check-out date of the reservation.
     * @return true if a reservation with the given details exists, false otherwise.
     */
    boolean existsByGuestNameAndGuestEmailAndGuestPhoneAndCheckInDateAndCheckOutDate(
            String guestName, String guestEmail, String guestPhone, Date checkInDate, Date checkOutDate);

    /**
     * Count the number of reservations with the specified check-in date.
     *
     * @param date The check-in date to count reservations for.
     * @return The number of reservations with the specified check-in date.
     */
    int countByCheckInDate(Date date);

    /**
     * Count the number of reservations with the specified check-out date.
     *
     * @param date The check-out date to count reservations for.
     * @return The number of reservations with the specified check-out date.
     */
    int countByCheckOutDate(Date date);

    /**
     * Count the number of reservations with a check-in date greater than or equal to the specified date.
     *
     * @param date The date to compare against.
     * @return The number of reservations with a check-in date greater than or equal to the specified date.
     */
    int countByCheckInDateGreaterThanEqual(Date date);

    /**
     * Find the top 5 most recent reservations ordered by check-in date in descending order.
     *
     * @return A list of the top 5 most recent reservations.
     */
    List<Reservation> findTop5ByOrderByCheckInDateDesc();

    /**
     * Find reservations where the guest's name contains the specified substring, ignoring case.
     *
     * @param guestName The substring to search for in guest names.
     * @return A list of reservations with guest names containing the specified substring.
     */
    List<Reservation> findByGuestNameContainingIgnoreCase(String guestName);

    /**
     * Find reservations for a specific room number.
     *
     * @param roomNumber The room number to search for.
     * @return A list of reservations for the specified room number.
     */
    List<Reservation> findByRoomRoomNumber(int roomNumber);
}

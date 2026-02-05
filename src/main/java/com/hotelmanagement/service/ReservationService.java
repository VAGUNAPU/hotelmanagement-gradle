package com.hotelmanagement.service;

import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Room;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ReservationService {
    void saveReservation(Reservation reservation);
    List<Reservation> getAllReservations();
    Reservation getReservationById(int id);
    List<Reservation> getReservationByDate(String startDate, String endDate);
    void deleteReservationById(int id);
    Reservation prepareReservationForSave(Reservation reservation, int paymentId, int reviewId);
    List<Room> getAllRooms();
    Map<Integer, Set<String>> getHotelNamesByRoomId();
    Set<String> getHotelsByReservationId(int reservationId);
    boolean existsReservation(Reservation reservation);
    boolean existsByReservationId(int id);
    List<Reservation> searchReservations(String searchCriteria);
    List<Reservation> searchByRoomNumber(int roomNumber);

}

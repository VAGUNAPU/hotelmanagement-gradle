package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.PaymentRepository;
import com.hotelmanagement.repository.ReservationRepository;
import com.hotelmanagement.repository.ReviewRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.serviceimpl.ReservationServiceImpl;

public class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        reservation = new Reservation();
        reservation.setReservationId(1);
        reservation.setGuestName("John Doe");
    }
    
    @Test
    void testSaveReservation() {
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        reservationService.saveReservation(reservation);

        verify(reservationRepository, times(1)).save(reservation);
    }
//    @Test
//    void testSaveReservation() {
//        Mockito.doNothing().when(reservationRepository).save(Mockito.any(Reservation.class));
//
//        reservationService.saveReservation(reservation);
//
//        Mockito.verify(reservationRepository, Mockito.times(1)).save(reservation);
//    }

    @Test
    void testGetAllReservations() {
        Reservation reservation1 = new Reservation();
        reservation1.setReservationId(1);
        reservation1.setGuestName("John Doe");

        Reservation reservation2 = new Reservation();
        reservation2.setReservationId(2);
        reservation2.setGuestName("Jane Doe");

        List<Reservation> mockReservations = Arrays.asList(reservation1, reservation2);
        Mockito.when(reservationRepository.findAll()).thenReturn(mockReservations);

        List<Reservation> reservations = reservationService.getAllReservations();

        assertEquals(2, reservations.size());
        assertEquals("John Doe", reservations.get(0).getGuestName());
        Mockito.verify(reservationRepository, Mockito.times(1)).findAll();
    }

    @Test
    void testGetReservationById() {
        Reservation reservation = new Reservation();
        reservation.setReservationId(1);
        reservation.setGuestName("John Doe");

        Mockito.when(reservationRepository.findById(1)).thenReturn(Optional.of(reservation));

        Reservation result = reservationService.getReservationById(1);

        assertNotNull(result);
        assertEquals("John Doe", result.getGuestName());
        Mockito.verify(reservationRepository, Mockito.times(1)).findById(1);
    }

    @Test
    void testGetReservationById_NotFound() {
        Mockito.when(reservationRepository.findById(1)).thenReturn(Optional.empty());

        Reservation result = reservationService.getReservationById(1);

        assertNull(result);
    }

    @Test
    void testGetReservationByDate() throws Exception {
        String startDate = "2024-12-01";
        String endDate = "2024-12-10";

        Reservation reservation1 = new Reservation();
        reservation1.setReservationId(1);
        reservation1.setGuestName("John Doe");
        reservation1.setCheckInDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-12-05"));
        reservation1.setCheckOutDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-12-07"));

        List<Reservation> mockReservations = List.of(reservation1);
        Mockito.when(reservationRepository.findByCheckInDateBetween(Mockito.any(Date.class), Mockito.any(Date.class)))
                .thenReturn(mockReservations);

        List<Reservation> reservations = reservationService.getReservationByDate(startDate, endDate);

        assertNotNull(reservations);
        assertEquals(1, reservations.size());
        assertEquals("John Doe", reservations.get(0).getGuestName());
    }

    @Test
    void testGetReservationByDate_InvalidDateFormat() {
        String startDate = "2024-12-01";
        String endDate = "invalid-date-format";

        List<Reservation> result = reservationService.getReservationByDate(startDate, endDate);

        assertNull(result);
    }

    @Test
    void testDeleteReservationById() {
        int reservationId = 1;

        reservationService.deleteReservationById(reservationId);

        Mockito.verify(reservationRepository, Mockito.times(1)).deleteById(reservationId);
    }

    @Test
    void testExistsReservation() {
        Reservation reservation = new Reservation();
        reservation.setGuestName("John Doe");
        reservation.setGuestEmail("john.doe@example.com");
        reservation.setGuestPhone("123456789");
        reservation.setCheckInDate(new Date());
        reservation.setCheckOutDate(new Date());

        Mockito.when(reservationRepository.existsByGuestNameAndGuestEmailAndGuestPhoneAndCheckInDateAndCheckOutDate(
                "John Doe", "john.doe@example.com", "123456789", reservation.getCheckInDate(), reservation.getCheckOutDate()))
                .thenReturn(true);

        boolean exists = reservationService.existsReservation(reservation);

        assertTrue(exists);
        Mockito.verify(reservationRepository, Mockito.times(1)).existsByGuestNameAndGuestEmailAndGuestPhoneAndCheckInDateAndCheckOutDate(
                "John Doe", "john.doe@example.com", "123456789", reservation.getCheckInDate(), reservation.getCheckOutDate());
    }

    @Test
    void testExistsReservation_NotExists() {
        Reservation reservation = new Reservation();
        reservation.setGuestName("John Doe");

        Mockito.when(reservationRepository.existsByGuestNameAndGuestEmailAndGuestPhoneAndCheckInDateAndCheckOutDate(
                "John Doe", null, null, null, null))
                .thenReturn(false);

        boolean exists = reservationService.existsReservation(reservation);

        assertFalse(exists);
    }
    
    @Test
    void testExistsByReservationId() {
        int reservationId = 1;

        // Mock the repository to return true if the reservation exists by ID
        when(reservationRepository.existsById(reservationId)).thenReturn(true);

        // Call the service method
        boolean exists = reservationService.existsByReservationId(reservationId);

        // Verify the result and repository interaction
        assertTrue(exists);
        verify(reservationRepository, times(1)).existsById(reservationId);
    }
    
    @Test
    void testPrepareReservationForSave() {
        int paymentId = 1;
        int reviewId = 1;

        Payment payment = new Payment();
        payment.setAmount(BigDecimal.valueOf(100));  // Pass an int, which is automatically converted to BigDecimal

        payment.setPaymentDate(new Date());
        payment.setPaymentStatus("Paid");

        Review review = new Review();
        review.setRating(5);
        review.setComment("Excellent");

        Room room = new Room();
        room.setRoomId(101);

        Reservation reservation = new Reservation();
        reservation.setReservationId(1);
        reservation.setGuestName("John Doe");
        reservation.setPayment(payment);
        reservation.setReview(review);
        reservation.setRoom(room);

        // Mock the repository calls
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(roomRepository.findById(room.getRoomId())).thenReturn(Optional.of(room));

        // Prepare the reservation
        Reservation preparedReservation = reservationService.prepareReservationForSave(reservation, paymentId, reviewId);

        // Assert that all entities are correctly associated
        assertNotNull(preparedReservation.getPayment());
        assertNotNull(preparedReservation.getReview());
        assertNotNull(preparedReservation.getRoom());

        // Verify repository calls
        verify(paymentRepository, times(1)).findById(paymentId);
        verify(reviewRepository, times(1)).findById(reviewId);
        verify(roomRepository, times(1)).findById(room.getRoomId());
    }
    @Test
    void testGetAllRooms() {
        Room room1 = new Room();
        room1.setRoomId(101);

        Room room2 = new Room();
        room2.setRoomId(102);

        List<Room> rooms = Arrays.asList(room1, room2);

        // Mock the repository to return the rooms list
        when(roomRepository.findAll()).thenReturn(rooms);

        // Call the service method
        List<Room> result = reservationService.getAllRooms();

        // Verify that the result is as expected
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(roomRepository, times(1)).findAll();
    }
    
    @Test
    void testSearchReservations_ById() {
        int reservationId = 1;
        Reservation reservation = new Reservation();
        reservation.setReservationId(reservationId);
        reservation.setGuestName("John Doe");

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        List<Reservation> result = reservationService.searchReservations(String.valueOf(reservationId));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getGuestName());
    }

    @Test
    void testSearchReservations_ByName() {
        String guestName = "John Doe";
        Reservation reservation = new Reservation();
        reservation.setGuestName(guestName);

        when(reservationRepository.findByGuestNameContainingIgnoreCase(guestName)).thenReturn(Arrays.asList(reservation));

        List<Reservation> result = reservationService.searchReservations(guestName);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getGuestName());
    }
    @Test
    void testSearchByRoomNumber() {
        int roomNumber = 101;
        Room room = new Room();
        room.setRoomNumber(roomNumber);

        Reservation reservation = new Reservation();
        reservation.setRoom(room);

        when(reservationRepository.findByRoomRoomNumber(roomNumber)).thenReturn(Arrays.asList(reservation));

        List<Reservation> result = reservationService.searchByRoomNumber(roomNumber);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(roomNumber, result.get(0).getRoom().getRoomNumber());
    }



}

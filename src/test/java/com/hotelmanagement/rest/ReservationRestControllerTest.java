package com.hotelmanagement.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.service.ReservationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Reservation REST controller.
 * This class verifies the correct functioning of endpoints related to reservations.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class ReservationRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private ReservationService reservationService; // Mocked service to simulate service layer behavior

    @Autowired
    private ObjectMapper objectMapper; // ObjectMapper to convert objects to JSON

    private SimpleDateFormat dateFormat; // Date format for parsing date strings

    /**
     * Setup method to initialize the date format before each test.
     */
    @BeforeEach
    void setUp() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    /**
     * Helper method to create a mock Reservation object.
     * @param id the ID of the reservation
     * @return a Reservation object with the specified ID
     * @throws Exception if parsing dates fails
     */
    private Reservation createMockReservation(int id) throws Exception {
        Reservation reservation = new Reservation();
        reservation.setReservationId(id);
        reservation.setGuestName("John Doe");
        reservation.setGuestEmail("john@example.com");
        reservation.setGuestPhone("1234567890");
        reservation.setCheckInDate(dateFormat.parse("2024-09-01"));
        reservation.setCheckOutDate(dateFormat.parse("2024-09-05"));
        reservation.setRoom(new Room());
        reservation.setPayment(new Payment());
        reservation.setReview(new Review());
        return reservation;
    }

    /**
     * Test the endpoint to get all reservations successfully.
     */
    @Test
    void getAllReservations_Success() throws Exception {
        Reservation reservation1 = createMockReservation(1);
        Reservation reservation2 = createMockReservation(2);
        when(reservationService.getAllReservations()).thenReturn(Arrays.asList(reservation1, reservation2));

        mockMvc.perform(get("/api/reservation/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reservationId").value(1))
                .andExpect(jsonPath("$[1].reservationId").value(2));

        verify(reservationService, times(1)).getAllReservations();
    }

    /**
     * Test the endpoint to get all reservations when the list is empty.
     */
    @Test
    void getAllReservations_EmptyList() throws Exception {
        when(reservationService.getAllReservations()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/reservation/all"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation list is empty"));

        verify(reservationService, times(1)).getAllReservations();
    }

    /**
     * Test the endpoint to get a specific reservation by its ID.
     */
    @Test
    void getReservation_Success() throws Exception {
        Reservation reservation = createMockReservation(1);
        when(reservationService.getReservationById(1)).thenReturn(reservation);

        mockMvc.perform(get("/api/reservation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(1));

        verify(reservationService, times(1)).getReservationById(1);
    }

    /**
     * Test the endpoint to get a specific reservation by its ID when the reservation is not found.
     */
    @Test
    void getReservation_NotFound() throws Exception {
        when(reservationService.getReservationById(1)).thenReturn(null);

        mockMvc.perform(get("/api/reservation/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation doesn't exist"));

        verify(reservationService, times(1)).getReservationById(1);
    }

    /**
     * Test the endpoint to get reservations by a date range.
     */
    @Test
    void getReservationsByDateRange_Success() throws Exception {
        Reservation reservation = createMockReservation(1);
        when(reservationService.getReservationByDate("2024-09-01", "2024-09-05"))
                .thenReturn(Collections.singletonList(reservation));

        mockMvc.perform(get("/api/reservations/date-range")
                        .param("startDate", "2024-09-01")
                        .param("endDate", "2024-09-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reservationId").value(1));

        verify(reservationService, times(1)).getReservationByDate("2024-09-01", "2024-09-05");
    }

    /**
     * Test the endpoint to create a new reservation.
     */
    @Test
    void postReservation_Success() throws Exception {
        Reservation reservation = createMockReservation(0);
        when(reservationService.existsReservation(any(Reservation.class))).thenReturn(false);

        mockMvc.perform(post("/api/reservation/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Reservation added successfully"));

        verify(reservationService, times(1)).existsReservation(any(Reservation.class));
        verify(reservationService, times(1)).saveReservation(any(Reservation.class));
    }

    /**
     * Test the endpoint to create a new reservation when the reservation already exists.
     */
    @Test
    void postReservation_AlreadyExists() throws Exception {
        Reservation reservation = createMockReservation(0);
        when(reservationService.existsReservation(any(Reservation.class))).thenReturn(true);

        mockMvc.perform(post("/api/reservation/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Reservation already exists"));

        verify(reservationService, times(1)).existsReservation(any(Reservation.class));
        verify(reservationService, never()).saveReservation(any(Reservation.class));
    }

    /**
     * Test the endpoint to update an existing reservation.
     */
    @Test
    void updateReservation_Success() throws Exception {
        Reservation reservation = createMockReservation(1);
        when(reservationService.existsByReservationId(1)).thenReturn(true);

        mockMvc.perform(put("/api/reservation/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Reservation updated successfully"));

        verify(reservationService, times(1)).existsByReservationId(1);
        verify(reservationService, times(1)).saveReservation(any(Reservation.class));
    }

    /**
     * Test the endpoint to update an existing reservation when the reservation is not found.
     */
    @Test
    void updateReservation_NotFound() throws Exception {
        Reservation reservation = createMockReservation(1);
        when(reservationService.existsByReservationId(1)).thenReturn(false);

        mockMvc.perform(put("/api/reservation/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation doesn't exist"));

        verify(reservationService, times(1)).existsByReservationId(1);
        verify(reservationService, never()).saveReservation(any(Reservation.class));
    }

    /**
     * Test the endpoint to delete a reservation by its ID.
     */
    @Test
    void deleteReservation_Success() throws Exception {
        when(reservationService.getReservationById(1)).thenReturn(createMockReservation(1));

        mockMvc.perform(delete("/api/reservation/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Reservation deleted successfully"));

        verify(reservationService, times(1)).getReservationById(1);
        verify(reservationService, times(1)).deleteReservationById(1);
    }

    /**
     * Test the endpoint to delete a reservation by its ID when the reservation is not found.
     */
    @Test
    void deleteReservation_NotFound() throws Exception {
        when(reservationService.getReservationById(1)).thenReturn(null);

        mockMvc.perform(delete("/api/reservation/delete/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation doesn't exist"));

        verify(reservationService, times(1)).getReservationById(1);
        verify(reservationService, never()).deleteReservationById(anyInt());
    }
}

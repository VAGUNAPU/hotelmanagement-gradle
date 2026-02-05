package com.hotelmanagement.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.HotelService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HotelRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HotelService hotelService;

    @Autowired
    private ObjectMapper objectMapper;

    private Hotel hotel;

    @BeforeEach
    void setUp() {
        hotel = new Hotel();
        hotel.setHotelId(1);
        hotel.setName("Test Hotel");
        hotel.setLocation("Test Location");
        hotel.setDescription("Test Description");
    }

    @Test
    void getAllHotels_shouldReturnHotelList() throws Exception {
        List<Hotel> hotelList = Collections.singletonList(hotel);
        when(hotelService.getAllHotels()).thenReturn(hotelList);

        mockMvc.perform(get("/api/hotels/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(hotelList.size()))
                .andExpect(jsonPath("$[0].name").value(hotel.getName()));

        verify(hotelService, times(1)).getAllHotels();
    }

    @Test
    void getAllHotels_shouldReturnNotFound_whenNoHotelsFound() throws Exception {
        when(hotelService.getAllHotels()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/hotels/all"))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel list is empty", Objects.requireNonNull(result.getResolvedException()).getMessage()));

        verify(hotelService, times(1)).getAllHotels();
    }

    @Test
    void getHotel_shouldReturnHotel_whenHotelExists() throws Exception {
        when(hotelService.getHotelById(anyInt())).thenReturn(hotel);

        mockMvc.perform(get("/api/hotels/{hotel_id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(hotel.getName()));

        verify(hotelService, times(1)).getHotelById(anyInt());
    }

    @Test
    void getHotel_shouldReturnNotFound_whenHotelDoesNotExist() throws Exception {
        when(hotelService.getHotelById(anyInt())).thenReturn(null);

        mockMvc.perform(get("/api/hotels/{hotel_id}", 1))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel doesn't exist", result.getResolvedException().getMessage()));

        verify(hotelService, times(1)).getHotelById(anyInt());
    }

    @Test
    void getHotelsByAmenityId_shouldReturnHotelList() throws Exception {
        List<Hotel> hotelList = Collections.singletonList(hotel);
        when(hotelService.getHotelsByAmenityId(anyInt())).thenReturn(hotelList);

        mockMvc.perform(get("/api/hotels/amenity/{amenity_id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(hotelList.size()))
                .andExpect(jsonPath("$[0].name").value(hotel.getName()));

        verify(hotelService, times(1)).getHotelsByAmenityId(anyInt());
    }

    @Test
    void getHotelsByAmenityId_shouldReturnNotFound_whenNoHotelsFound() throws Exception {
        when(hotelService.getHotelsByAmenityId(anyInt())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/hotels/amenity/{amenity_id}", 1))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel list is empty", result.getResolvedException().getMessage()));

        verify(hotelService, times(1)).getHotelsByAmenityId(anyInt());
    }

    @Test
    void createHotel_shouldAddHotel() throws Exception {
        // Given a hotel object to be created
        Hotel hotel = new Hotel(); // Initialize with appropriate values
        hotel.setName("Test Hotel");
        hotel.setLocation("Test Location");
        // Mock the behavior of the hotelService
        when(hotelService.existsHotel(any(Hotel.class))).thenReturn(false);
        doNothing().when(hotelService).saveHotel(any(Hotel.class));

        // When the POST request is performed
        ResultActions resultActions = mockMvc.perform(post("/api/hotels/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel)))
                // Then expect a 200 OK status and the success message in the exception
                .andExpect(status().isCreated()) // Change this if you expect 201 but throwing exception with success message
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof CustomException))
                .andExpect(result -> assertEquals("Hotel added successfully", result.getResolvedException().getMessage()));

        // Verify that the saveHotel method was called once
        verify(hotelService, times(1)).saveHotel(any(Hotel.class));
    }

    @Test
    void createHotel_shouldReturnConflict_whenHotelAlreadyExists() throws Exception {
        when(hotelService.existsHotel(any(Hotel.class))).thenReturn(true);

        mockMvc.perform(post("/api/hotels/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel)))
                .andExpect(status().isConflict())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel already exists", result.getResolvedException().getMessage()));

        verify(hotelService, times(0)).saveHotel(any(Hotel.class));
    }

    @Test
    void updateHotel_shouldUpdateHotel() throws Exception {
        when(hotelService.existsByHotelId(anyInt())).thenReturn(true);
        doNothing().when(hotelService).saveHotel(any(Hotel.class));

        mockMvc.perform(put("/api/hotels/update/{hotel_id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel)))
                .andExpect(status().isOk())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel updated successfully", result.getResolvedException().getMessage()));

        verify(hotelService, times(1)).saveHotel(any(Hotel.class));
    }

    @Test
    void updateHotel_shouldReturnNotFound_whenHotelDoesNotExist() throws Exception {
        when(hotelService.existsByHotelId(anyInt())).thenReturn(false);

        mockMvc.perform(put("/api/hotels/update/{hotel_id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel)))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel doesn't exist", result.getResolvedException().getMessage()));

        verify(hotelService, times(0)).saveHotel(any(Hotel.class));
    }

    @Test
    void deleteHotel_shouldDeleteHotel() throws Exception {
        when(hotelService.existsByHotelId(anyInt())).thenReturn(true);

        mockMvc.perform(delete("/api/hotels/delete/{hotel_id}", 1))
                .andExpect(status().isOk());

        verify(hotelService, times(1)).deleteHotel(anyInt());
    }

    @Test
    void deleteHotel_shouldReturnNotFound_whenHotelDoesNotExist() throws Exception {
        when(hotelService.existsByHotelId(anyInt())).thenReturn(false);

        ResultActions resultActions;
        resultActions = mockMvc.perform(delete("/api/hotels/delete/{hotel_id}", 1))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(CustomException.class, result.getResolvedException()))
                .andExpect(result -> assertEquals("Hotel doesn't exist", Objects.requireNonNull(result.getResolvedException()).getMessage()));

        verify(hotelService, times(0)).deleteHotel(anyInt());
    }
}
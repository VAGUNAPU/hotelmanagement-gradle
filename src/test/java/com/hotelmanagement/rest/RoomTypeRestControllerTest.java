package com.hotelmanagement.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.RoomTypeService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the RoomType REST controller.
 * This class ensures that the endpoints for managing room types are working correctly.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class RoomTypeRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private RoomTypeService roomTypeService; // Mocked service to simulate service layer behavior

    /**
     * Test the endpoint to get a room type by its ID successfully.
     */
    @Test
    void testGetRoomType_Success() throws Exception {
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId(1);
        roomType.setTypeName("Deluxe");
        roomType.setDescription("Spacious room with sea view");
        roomType.setMaxOccupancy(2);
        roomType.setPricePerNight(BigDecimal.valueOf(150.00));

        when(roomTypeService.findRoomTypeById(1)).thenReturn(roomType);

        mockMvc.perform(get("/api/RoomType/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomTypeId").value(1))
                .andExpect(jsonPath("$.typeName").value("Deluxe"))
                .andExpect(jsonPath("$.description").value("Spacious room with sea view"))
                .andExpect(jsonPath("$.maxOccupancy").value(2))
                .andExpect(jsonPath("$.pricePerNight").value(150.00));
    }

    /**
     * Test the endpoint to get a room type by its ID when the room type is not found.
     */
    @Test
    void testGetRoomType_NotFound() throws Exception {
        when(roomTypeService.findRoomTypeById(1)).thenReturn(null);

        mockMvc.perform(get("/api/RoomType/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room type not found"));
    }

    /**
     * Test the endpoint to create a new room type successfully.
     */
    @Test
    void testCreateRoomType_Success() throws Exception {
        RoomType roomType = new RoomType();
        roomType.setTypeName("Standard");
        roomType.setDescription("Basic room");
        roomType.setMaxOccupancy(2);
        roomType.setPricePerNight(BigDecimal.valueOf(100.00));

        when(roomTypeService.existsRoomType(any(RoomType.class))).thenReturn(false);

        mockMvc.perform(post("/api/RoomType/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(roomType)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Room Type added successfully"));
    }

    /**
     * Test the endpoint to create a room type that already exists.
     */
    @Test
    void testCreateRoomType_Conflict() throws Exception {
        RoomType roomType = new RoomType();
        roomType.setTypeName("Deluxe");
        roomType.setDescription("Luxurious room");
        roomType.setMaxOccupancy(3);
        roomType.setPricePerNight(BigDecimal.valueOf(200.00));

        when(roomTypeService.existsRoomType(any(RoomType.class))).thenReturn(true);

        mockMvc.perform(post("/api/RoomType/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(roomType)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Room Type already exists"));
    }

    /**
     * Test the endpoint to update an existing room type successfully.
     */
    @Test
    void testUpdateRoomType_Success() throws Exception {
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId(1);
        roomType.setTypeName("Updated Deluxe");
        roomType.setDescription("Updated description");
        roomType.setMaxOccupancy(2);
        roomType.setPricePerNight(BigDecimal.valueOf(175.00));

        when(roomTypeService.existsRoomType(any(RoomType.class))).thenReturn(false);

        mockMvc.perform(put("/api/RoomType/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(roomType)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Room Type updated successfully"));
    }

    /**
     * Test the endpoint to update a room type when the room type does not exist.
     */
    @Test
    void testUpdateRoomType_NotFound() throws Exception {
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId(1);
        roomType.setTypeName("Non-existing Room");
        roomType.setDescription("Description");
        roomType.setMaxOccupancy(1);
        roomType.setPricePerNight(BigDecimal.valueOf(50.00));

        when(roomTypeService.existsRoomType(any(RoomType.class))).thenReturn(true);

        mockMvc.perform(put("/api/RoomType/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(roomType)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room Type does not exist"));
    }

    /**
     * Test the endpoint to delete an existing room type successfully.
     */
    @Test
    void testDeleteRoomType_Success() throws Exception {
        when(roomTypeService.existsRoomTypeById(1)).thenReturn(true);

        mockMvc.perform(delete("/api/RoomType/delete/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Room type deleted successfully"));
    }

    /**
     * Test the endpoint to delete a room type when the room type does not exist.
     */
    @Test
    void testDeleteRoomType_NotFound() throws Exception {
        when(roomTypeService.existsRoomTypeById(1)).thenReturn(false);

        mockMvc.perform(delete("/api/RoomType/delete/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room type doesn't exist"));
    }
}

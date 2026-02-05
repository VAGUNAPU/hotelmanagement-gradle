package com.hotelmanagement.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.RoomService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Room REST controller.
 * This class ensures that the endpoints for managing rooms are working correctly.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class RoomRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private RoomService roomService; // Mocked service to simulate service layer behavior

    private Room room; // Sample room object used in tests
    private ObjectMapper objectMapper = new ObjectMapper(); // Jackson ObjectMapper for JSON serialization

    /**
     * Setup method to initialize the test room object before each test.
     */
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        room = new Room();
        room.setRoomId(1);
        room.setRoomNumber(101);
        RoomType roomType = new RoomType();
        roomType.setTypeName("Standard");
        roomType.setDescription("Basic room");
        roomType.setMaxOccupancy(2);
        roomType.setPricePerNight(BigDecimal.valueOf(100.00));
        room.setRoomType(roomType);
    }

    /**
     * Test the endpoint to create a new room successfully.
     */
    @Test
    public void testCreateRoom_Success() throws Exception {
        when(roomService.existsRoom(any(Room.class))).thenReturn(false);
        doNothing().when(roomService).saveRoom(any(Room.class));

        // Serialize room object to JSON
        String roomJson = objectMapper.writeValueAsString(room);

        mockMvc.perform(post("/api/rooms/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson)) // Use ObjectMapper to convert to JSON
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Room added successfully"));
    }

    /**
     * Test the endpoint to create a room that already exists.
     */
    @Test
    public void testCreateRoom_RoomAlreadyExists() throws Exception {
        when(roomService.existsRoom(any(Room.class))).thenReturn(true);

        String roomJson = objectMapper.writeValueAsString(room);

        mockMvc.perform(post("/api/rooms/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Room already exists"));
    }

    /**
     * Test the endpoint to get all rooms successfully.
     */
    @Test
    public void testGetAllRooms_Success() throws Exception {
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        when(roomService.getAllRooms()).thenReturn(rooms);

        mockMvc.perform(get("/api/room/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value(101));
    }

    /**
     * Test the endpoint to get all rooms when no rooms are found.
     */
    @Test
    public void testGetAllRooms_NoRoomsFound() throws Exception {
        when(roomService.getAllRooms()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/room/all"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETALLFAILS"))
                .andExpect(jsonPath("$.message").value("Room list is empty"));
    }

    /**
     * Test the endpoint to get a specific room by its ID.
     */
    @Test
    public void testGetRoomById_Success() throws Exception {
        when(roomService.getRoomById(1)).thenReturn(room);

        mockMvc.perform(get("/api/room/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomNumber").value(101));
    }

    /**
     * Test the endpoint to get a specific room by its ID when the room is not found.
     */
    @Test
    public void testGetRoomById_RoomNotFound() throws Exception {
        when(roomService.getRoomById(1)).thenReturn(null);

        mockMvc.perform(get("/api/room/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room doesn't exist"));
    }

    /**
     * Test the endpoint to get available rooms by room type ID.
     */
    @Test
    public void testGetAvailableRoomsByRoomTypeId_Success() throws Exception {
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        when(roomService.getRoomsByAvailableRoomByRoomType(1)).thenReturn(rooms);

        mockMvc.perform(get("/api/rooms/available/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value(101));
    }

    /**
     * Test the endpoint to get available rooms by room type ID when no rooms are found.
     */
    @Test
    public void testGetAvailableRoomsByRoomTypeId_NoRoomsFound() throws Exception {
        when(roomService.getRoomsByAvailableRoomByRoomType(1)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/rooms/available/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room list is empty"));
    }

    /**
     * Test the endpoint to get rooms by location.
     */
    @Test
    public void testGetRoomsByLocation_Success() throws Exception {
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        when(roomService.getRoomsByLocation("NYC")).thenReturn(rooms);

        mockMvc.perform(get("/api/rooms/location/NYC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value(101));
    }

    /**
     * Test the endpoint to get rooms by location when no rooms are found.
     */
    @Test
    public void testGetRoomsByLocation_NoRoomsFound() throws Exception {
        when(roomService.getRoomsByLocation("NYC")).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/rooms/location/NYC"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room list is empty"));
    }

    /**
     * Test the endpoint to get rooms by amenities.
     */
    @Test
    public void testGetRoomsByAmenities_Success() throws Exception {
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);
        when(roomService.getRoomsByAmenityId(1)).thenReturn(rooms);

        mockMvc.perform(get("/api/rooms/amenities/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value(101));
    }

    /**
     * Test the endpoint to get rooms by amenities when no rooms are found.
     */
    @Test
    public void testGetRoomsByAmenities_NoRoomsFound() throws Exception {
        when(roomService.getRoomsByAmenityId(1)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/rooms/amenities/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room list is empty"));
    }

    /**
     * Test the endpoint to update an existing room.
     */
    @Test
    public void testUpdateRoom_Success() throws Exception {
        when(roomService.existsByRoomId(1)).thenReturn(false);
        doNothing().when(roomService).saveRoom(any(Room.class));

        // Convert the room object to JSON for update
        String roomJson = objectMapper.writeValueAsString(room);

        mockMvc.perform(put("/api/room/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Room updated successfully"));
    }

    /**
     * Test the endpoint to update a room when the room is not found.
     */
    @Test
    public void testUpdateRoom_RoomNotFound() throws Exception {
        when(roomService.existsByRoomId(1)).thenReturn(true);

        String roomJson = objectMapper.writeValueAsString(room);

        mockMvc.perform(put("/api/room/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room does not exist"));
    }

    /**
     * Test the endpoint to delete an existing room.
     */
    @Test
    public void testDeleteRoom_Success() throws Exception {
        when(roomService.existsByRoomId(1)).thenReturn(false);
        doNothing().when(roomService).deleteRoomById(1);

        mockMvc.perform(delete("/api/room/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Room deleted successfully"));
    }

    /**
     * Test the endpoint to delete a room when the room is not found.
     */
    @Test
    public void testDeleteRoom_RoomNotFound() throws Exception {
        when(roomService.existsByRoomId(1)).thenReturn(true);

        mockMvc.perform(delete("/api/room/delete/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Room doesn't exist"));
    }
}

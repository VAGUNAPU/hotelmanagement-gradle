package com.hotelmanagement.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.service.AmenityService;

/**
 * Integration tests for the Amenity REST controller.
 * This class tests all the endpoints for managing amenities through the REST API.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AmenityRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private AmenityService amenityService; // Mocked service to test controller behavior

    @Autowired
    private ObjectMapper objectMapper; // For converting objects to JSON and vice versa

    private Amenity testAmenity; // Sample amenity object for testing

    /**
     * Setup method to initialize the test data before each test.
     */
    @BeforeEach
    void setUp() {
        testAmenity = new Amenity();
        testAmenity.setAmenityId(1);
        testAmenity.setName("Test Amenity");
        testAmenity.setDescription("Test Description");
    }

    /**
     * Test the endpoint to get all amenities successfully.
     */
    @Test
    public void testGetAllAmenities_Success() throws Exception {
        when(amenityService.getAllAmenities()).thenReturn(Arrays.asList(testAmenity));

        mockMvc.perform(get("/api/amenity/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].amenityId").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Amenity"));
    }

    /**
     * Test the endpoint to get all amenities when the list is empty.
     */
    @Test
    public void testGetAllAmenities_EmptyList() throws Exception {
        when(amenityService.getAllAmenities()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/amenity/all"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity list is empty"));
    }

    /**
     * Test the endpoint to get a specific amenity by its ID.
     */
    @Test
    public void testGetAmenityById_Success() throws Exception {
        when(amenityService.getAmenityById(1)).thenReturn(testAmenity);

        mockMvc.perform(get("/api/amenity/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.amenityId").value(1))
                .andExpect(jsonPath("$.name").value("Test Amenity"));
    }

    /**
     * Test the endpoint to get a specific amenity by its ID when the amenity is not found.
     */
    @Test
    public void testGetAmenityById_NotFound() throws Exception {
        when(amenityService.getAmenityById(anyInt())).thenReturn(null);

        mockMvc.perform(get("/api/amenity/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity doesn't exist"));
    }

    /**
     * Test the endpoint to get amenities by hotel ID.
     */
    @Test
    public void testGetAmenitiesByHotel_Success() throws Exception {
        when(amenityService.getAmenitiesByHotelId(1)).thenReturn(Arrays.asList(testAmenity));

        mockMvc.perform(get("/api/amenity/hotel/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].amenityId").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Amenity"));
    }

    /**
     * Test the endpoint to get amenities by hotel ID when no amenities are found.
     */
    @Test
    public void testGetAmenitiesByHotel_EmptyList() throws Exception {
        when(amenityService.getAmenitiesByHotelId(anyInt())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/amenity/hotel/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity not found with given hotel id"));
    }

    /**
     * Test the endpoint to get amenities by room ID.
     */
    @Test
    public void testGetAmenitiesByRoom_Success() throws Exception {
        when(amenityService.getAmenitiesByRoomId(1)).thenReturn(Arrays.asList(testAmenity));

        mockMvc.perform(get("/api/amenity/room/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].amenityId").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Amenity"));
    }

    /**
     * Test the endpoint to get amenities by room ID when no amenities are found.
     */
    @Test
    public void testGetAmenitiesByRoom_EmptyList() throws Exception {
        when(amenityService.getAmenitiesByRoomId(anyInt())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/amenity/room/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity not found with given room id"));
    }

    /**
     * Test the endpoint to create a new amenity.
     */
    @Test
    public void testCreateAmenity_Success() throws Exception {
        when(amenityService.existsAmenity(any(Amenity.class))).thenReturn(false);
        doNothing().when(amenityService).saveAmenity(any(Amenity.class));

        mockMvc.perform(post("/api/amenity/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAmenity)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity added successfully"));
    }

    /**
     * Test the endpoint to create a new amenity when it already exists.
     */
    @Test
    public void testCreateAmenity_AlreadyExists() throws Exception {
        when(amenityService.existsAmenity(any(Amenity.class))).thenReturn(true);

        mockMvc.perform(post("/api/amenity/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAmenity)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity already exists"));
    }

    /**
     * Test the endpoint to update an existing amenity.
     */
    @Test
    public void testUpdateAmenity_Success() throws Exception {
        when(amenityService.existsAmenityById(1)).thenReturn(true);
        doNothing().when(amenityService).saveAmenity(any(Amenity.class));

        mockMvc.perform(put("/api/amenity/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAmenity)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity updated successfully"));
    }

    /**
     * Test the endpoint to update an existing amenity when it is not found.
     */
    @Test
    public void testUpdateAmenity_NotFound() throws Exception {
        when(amenityService.existsAmenityById(1)).thenReturn(false);

        mockMvc.perform(put("/api/amenity/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAmenity)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity doesn't exist"));
    }

    /**
     * Test the endpoint to delete an existing amenity.
     */
    @Test
    public void testDeleteAmenity_Success() throws Exception {
        when(amenityService.existsAmenityById(1)).thenReturn(true);
        doNothing().when(amenityService).deleteAmenity(1);

        mockMvc.perform(delete("/api/amenity/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity deleted successfully"));
    }

    /**
     * Test the endpoint to delete an existing amenity when it is not found.
     */
    @Test
    public void testDeleteAmenity_NotFound() throws Exception {
        when(amenityService.existsAmenityById(1)).thenReturn(false);

        mockMvc.perform(delete("/api/amenity/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Amenity doesn't exist"));
    }
}

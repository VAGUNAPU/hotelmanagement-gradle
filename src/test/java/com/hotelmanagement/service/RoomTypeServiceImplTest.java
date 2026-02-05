package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.RoomTypeRepository;
import com.hotelmanagement.serviceimpl.RoomTypeServiceImpl;

class RoomTypeServiceImplTest {

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @InjectMocks
    private RoomTypeServiceImpl roomTypeService;

    private RoomType roomType;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup mock RoomType entity
        roomType = new RoomType();
        roomType.setRoomTypeId(1);
        roomType.setTypeName("Deluxe");
        roomType.setDescription("Spacious and luxurious room");
        roomType.setMaxOccupancy(2);
    }

    /**
     * Test for saving or updating a RoomType.
     */
    @Test
    void testSaveRoomType() {
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(roomType);

        roomTypeService.saveRoomType(roomType);

        verify(roomTypeRepository, times(1)).save(roomType);
    }

    /**
     * Test for retrieving all RoomType entities.
     */
    @Test
    void testGetAllRoomTypes() {
        List<RoomType> roomTypes = new ArrayList<>();
        roomTypes.add(roomType);

        when(roomTypeRepository.findAll()).thenReturn(roomTypes);

        List<RoomType> result = roomTypeService.getAllRoomTypes();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Deluxe", result.get(0).getTypeName());
    }

    /**
     * Test for finding a RoomType by ID.
     */
    @Test
    void testFindRoomTypeById() {
        when(roomTypeRepository.findById(anyInt())).thenReturn(Optional.of(roomType));

        RoomType result = roomTypeService.findRoomTypeById(1);

        assertNotNull(result);
        assertEquals("Deluxe", result.getTypeName());
    }

    /**
     * Test for finding a RoomType by ID when not found.
     */
    @Test
    void testFindRoomTypeById_NotFound() {
        when(roomTypeRepository.findById(anyInt())).thenReturn(Optional.empty());

        RoomType result = roomTypeService.findRoomTypeById(1);

        assertNull(result);
    }

    /**
     * Test for deleting a RoomType by ID.
     */
    @Test
    void testDeleteRoomTypeById() {
        doNothing().when(roomTypeRepository).deleteById(anyInt());

        roomTypeService.deleteRoomTypeById(1);

        verify(roomTypeRepository, times(1)).deleteById(1);
    }

    /**
     * Test for checking if a RoomType exists with the given attributes.
     */
    @Test
    void testExistsRoomType() {
        when(roomTypeRepository.existsByTypeNameAndDescriptionAndMaxOccupancy(anyString(), anyString(), anyInt()))
                .thenReturn(true);

        boolean result = roomTypeService.existsRoomType(roomType);

        assertTrue(result);
    }

    /**
     * Test for checking if a RoomType exists with the given attributes when not found.
     */
    @Test
    void testExistsRoomType_NotFound() {
        when(roomTypeRepository.existsByTypeNameAndDescriptionAndMaxOccupancy(anyString(), anyString(), anyInt()))
                .thenReturn(false);

        boolean result = roomTypeService.existsRoomType(roomType);

        assertFalse(result);
    }

    /**
     * Test for checking if a RoomType exists by its ID.
     */
    @Test
    void testExistsRoomTypeById() {
        when(roomTypeRepository.existsById(anyInt())).thenReturn(true);

        boolean result = roomTypeService.existsRoomTypeById(1);

        assertTrue(result);
    }

    /**
     * Test for checking if a RoomType exists by its ID when not found.
     */
    @Test
    void testExistsRoomTypeById_NotFound() {
        when(roomTypeRepository.existsById(anyInt())).thenReturn(false);

        boolean result = roomTypeService.existsRoomTypeById(1);

        assertFalse(result);
    }
}

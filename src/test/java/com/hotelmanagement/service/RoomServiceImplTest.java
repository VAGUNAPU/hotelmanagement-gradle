package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyShort;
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

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.repository.RoomTypeRepository;
import com.hotelmanagement.serviceimpl.RoomServiceImpl;

class RoomServiceImplTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @Mock
    private AmenityRepository amenityRepository;

    @InjectMocks
    private RoomServiceImpl roomService;

    private Room room;
    private RoomType roomType;
    private Amenity amenity;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup mock entities
        roomType = new RoomType();
        roomType.setRoomTypeId(1);
        roomType.setTypeName("Deluxe");

        amenity = new Amenity();
        amenity.setAmenityId(1);
        amenity.setName("WiFi");

        room = new Room();
        room.setRoomId(1);
        room.setRoomNumber(101);
        room.setRoomType(roomType);
        room.setAmenities(List.of(amenity));
        room.setIsAvailable((short) 1);
    }

    /**
     * Test for saving a room.
     */
    @Test
    void testSaveRoom() {
        when(roomRepository.save(any(Room.class))).thenReturn(room);

        roomService.saveRoom(room);

        verify(roomRepository, times(1)).save(room);
    }

    /**
     * Test for retrieving all rooms.
     */
    @Test
    void testGetAllRooms() {
        List<Room> rooms = new ArrayList<>();
        rooms.add(room);

        when(roomRepository.findAll()).thenReturn(rooms);

        List<Room> result = roomService.getAllRooms();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving a room by ID.
     */
    @Test
    void testGetRoomById() {
        when(roomRepository.findById(anyInt())).thenReturn(Optional.of(room));

        Room result = roomService.getRoomById(1);

        assertNotNull(result);
        assertEquals(101, result.getRoomNumber());
    }

    /**
     * Test for retrieving a room by ID when not found.
     */
    @Test
    void testGetRoomById_NotFound() {
        when(roomRepository.findById(anyInt())).thenReturn(Optional.empty());

        Room result = roomService.getRoomById(1);

        assertNull(result);
    }

    /**
     * Test for retrieving available rooms by room type.
     */
    @Test
    void testGetRoomsByAvailableRoomByRoomType() {
        List<Room> availableRooms = new ArrayList<>();
        availableRooms.add(room);

        when(roomRepository.getRoomsByIsAvailableAndRoomTypeRoomTypeId(anyShort(), anyInt()))
                .thenReturn(availableRooms);

        List<Room> result = roomService.getRoomsByAvailableRoomByRoomType(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving rooms by location.
     */
    @Test
    void testGetRoomsByLocation() {
        List<Room> roomsByLocation = new ArrayList<>();
        roomsByLocation.add(room);

        when(roomRepository.findByAmenitiesHotelsLocation(anyString())).thenReturn(roomsByLocation);

        List<Room> result = roomService.getRoomsByLocation("New York");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving rooms by amenity ID.
     */
    @Test
    void testGetRoomsByAmenityId() {
        List<Room> roomsByAmenityId = new ArrayList<>();
        roomsByAmenityId.add(room);

        when(roomRepository.findByAmenitiesAmenityId(anyInt())).thenReturn(roomsByAmenityId);

        List<Room> result = roomService.getRoomsByAmenityId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for deleting a room by ID.
     */
    @Test
    void testDeleteRoomById() {
        doNothing().when(roomRepository).deleteById(anyInt());

        roomService.deleteRoomById(1);

        verify(roomRepository, times(1)).deleteById(1);
    }

    /**
     * Test for checking if a room exists by its room number and room type.
     */
    @Test
    void testExistsRoom() {
        when(roomRepository.existsByRoomNumberAndRoomType(anyInt(), any(RoomType.class))).thenReturn(true);

        boolean result = roomService.existsRoom(room);

        assertTrue(result);
    }

    /**
     * Test for checking if a room exists by its ID.
     */
   
    
    
    
    @Test
    void testExistsByRoomId() {
        when(roomRepository.existsById(anyInt())).thenReturn(true);

        roomService.existsByRoomId(1);

        verify(roomRepository, times(1)).existsById(1);

    }

    /**
     * Test for checking if a room exists by its room number.
     */
    @Test
    void testExistsByRoomNumber() {
        when(roomRepository.existsByRoomNumber(anyInt())).thenReturn(true);

        roomService.existsByRoomNumber(101);

        verify(roomRepository, times(1)).existsByRoomNumber(101);
    }

    /**
     * Test for preparing a room for save by setting RoomType and amenities.
     */
    @Test
    void testPrepareRoomForSave() {
        List<Integer> amenityIds = new ArrayList<>();
        amenityIds.add(1);  // WiFi amenity

        when(roomTypeRepository.findById(anyInt())).thenReturn(Optional.of(roomType));
        when(amenityRepository.findAllById(anyList())).thenReturn(List.of(amenity));

        Room result = roomService.prepareRoomForSave(room, 1, amenityIds);

        assertNotNull(result);
        assertNotNull(result.getRoomType());
        assertFalse(result.getAmenities().isEmpty());
        assertEquals("WiFi", result.getAmenities().get(0).getName());
    }

    /**
     * Test for retrieving all room types.
     */
    @Test
    void testGetAllRoomTypes() {
        List<RoomType> roomTypes = new ArrayList<>();
        roomTypes.add(roomType);

        when(roomTypeRepository.findAll()).thenReturn(roomTypes);

        List<RoomType> result = roomService.getAllRoomTypes();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for retrieving all amenities.
     */
    @Test
    void testGetAllAmenities() {
        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findAll()).thenReturn(amenities);

        List<Amenity> result = roomService.getAllAmenities();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for searching rooms by amenity name.
     */
    @Test
    void testSearchByAmenityName() {
        List<Room> roomsByAmenityName = new ArrayList<>();
        roomsByAmenityName.add(room);

        when(roomRepository.findByAmenitiesNameContainingIgnoreCase(anyString())).thenReturn(roomsByAmenityName);

        List<Room> result = roomService.searchByAmenityName("WiFi");

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}

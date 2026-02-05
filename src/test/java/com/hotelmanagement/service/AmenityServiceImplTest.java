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

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.serviceimpl.AmenityServiceImpl;

class AmenityServiceImplTest {

    @Mock
    private AmenityRepository amenityRepository;

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private AmenityServiceImpl amenityService;

    private Amenity amenity;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setting up a mock Amenity entity
        amenity = new Amenity();
        amenity.setAmenityId(1);
        amenity.setName("Free Wi-Fi");
        amenity.setDescription("High-speed internet");
    }

    @Test
    void testGetAllAmenities() {
        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findAll()).thenReturn(amenities);

        List<Amenity> result = amenityService.getAllAmenities();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Free Wi-Fi", result.get(0).getName());
    }

    @Test
    void testGetAmenityById() {
        when(amenityRepository.findById(anyInt())).thenReturn(Optional.of(amenity));

        Amenity result = amenityService.getAmenityById(1);

        assertNotNull(result);
        assertEquals("Free Wi-Fi", result.getName());
    }

    @Test
    void testGetAmenityById_NotFound() {
        when(amenityRepository.findById(anyInt())).thenReturn(Optional.empty());

        Amenity result = amenityService.getAmenityById(1);

        assertNull(result);
    }

    @Test
    void testGetAmenitiesByHotelId() {
        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findByHotelsHotelId(anyInt())).thenReturn(amenities);

        List<Amenity> result = amenityService.getAmenitiesByHotelId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Free Wi-Fi", result.get(0).getName());
    }

    @Test
    void testGetAmenitiesByRoomId() {
        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findByRoomsRoomId(anyInt())).thenReturn(amenities);

        List<Amenity> result = amenityService.getAmenitiesByRoomId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Free Wi-Fi", result.get(0).getName());
    }

    @Test
    void testSaveAmenity() {
        when(amenityRepository.save(any(Amenity.class))).thenReturn(amenity);

        amenityService.saveAmenity(amenity);

        verify(amenityRepository, times(1)).save(amenity);
    }

    @Test
    void testDeleteAmenity() {
        doNothing().when(amenityRepository).deleteById(anyInt());

        amenityService.deleteAmenity(1);

        verify(amenityRepository, times(1)).deleteById(1);
    }

    @Test
    void testExistsAmenity() {
        when(amenityRepository.existsByNameAndDescription(anyString(), anyString())).thenReturn(true);

        boolean result = amenityService.existsAmenity(amenity);

        assertTrue(result);
    }

    @Test
    void testExistsAmenity_NotFound() {
        when(amenityRepository.existsByNameAndDescription(anyString(), anyString())).thenReturn(false);

        boolean result = amenityService.existsAmenity(amenity);

        assertFalse(result);
    }

    @Test
    void testExistsAmenityById() {
        when(amenityRepository.existsById(anyInt())).thenReturn(true);

        boolean result = amenityService.existsAmenityById(1);

        assertTrue(result);
    }

    @Test
    void testPrepareAmenityForSave() {
        List<Integer> hotelIds = new ArrayList<>();
        hotelIds.add(1);
        List<Integer> roomIds = new ArrayList<>();
        roomIds.add(1);

        Hotel hotel = new Hotel();
        hotel.setHotelId(1);
        Room room = new Room();
        room.setRoomId(1);

        List<Hotel> hotels = new ArrayList<>();
        hotels.add(hotel);

        List<Room> rooms = new ArrayList<>();
        rooms.add(room);

        when(hotelRepository.findAllById(hotelIds)).thenReturn(hotels);
        when(roomRepository.findAllById(roomIds)).thenReturn(rooms);

        Amenity result = amenityService.prepareAmenityForSave(amenity, hotelIds, roomIds);

        assertNotNull(result);
        assertEquals(1, result.getHotels().size());
        assertEquals(1, result.getRooms().size());
    }

    @Test
    void testGetAllHotels() {
        List<Hotel> hotels = new ArrayList<>();
        Hotel hotel = new Hotel();
        hotel.setHotelId(1);
        hotels.add(hotel);

        when(hotelRepository.findAll()).thenReturn(hotels);

        List<Hotel> result = amenityService.getAllHotels();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getHotelId());
    }

    @Test
    void testGetAllRooms() {
        List<Room> rooms = new ArrayList<>();
        Room room = new Room();
        room.setRoomId(1);
        rooms.add(room);

        when(roomRepository.findAll()).thenReturn(rooms);

        List<Room> result = amenityService.getAllRooms();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getRoomId());
    }
}

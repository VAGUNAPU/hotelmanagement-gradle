package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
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
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelRepository;
import com.hotelmanagement.serviceimpl.HotelServiceImpl;

class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private AmenityRepository amenityRepository;

    @InjectMocks
    private HotelServiceImpl hotelService;

    private Hotel hotel;
    private Amenity amenity;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup mock hotel and amenity
        hotel = new Hotel();
        hotel.setHotelId(1);
        hotel.setName("Hotel A");
        hotel.setLocation("New York");
        hotel.setDescription("Luxury Hotel");

        amenity = new Amenity();
        amenity.setAmenityId(1);
        amenity.setName("WiFi");
        amenity.setDescription("Free high-speed internet");
    }

    /**
     * Test for saving a hotel.
     */
    @Test
    void testSaveHotel() {
        when(hotelRepository.save(any(Hotel.class))).thenReturn(hotel);

        hotelService.saveHotel(hotel);

        verify(hotelRepository, times(1)).save(hotel);
    }

    /**
     * Test for getting all hotels.
     */
    @Test
    void testGetAllHotels() {
        List<Hotel> hotels = new ArrayList<>();
        hotels.add(hotel);

        when(hotelRepository.findAll()).thenReturn(hotels);

        List<Hotel> result = hotelService.getAllHotels();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for getting a hotel by its ID.
     */
    @Test
    void testGetHotelById() {
        when(hotelRepository.findById(anyInt())).thenReturn(Optional.of(hotel));

        Hotel result = hotelService.getHotelById(1);

        assertNotNull(result);
        assertEquals("Hotel A", result.getName());
    }

    /**
     * Test for getting a hotel by ID when not found.
     */
    @Test
    void testGetHotelById_NotFound() {
        when(hotelRepository.findById(anyInt())).thenReturn(Optional.empty());

        Hotel result = hotelService.getHotelById(1);

        assertNull(result);
    }

    /**
     * Test for getting hotels by amenity ID.
     */
    @Test
    void testGetHotelsByAmenityId() {
        List<Hotel> hotelsByAmenity = new ArrayList<>();
        hotelsByAmenity.add(hotel);

        when(hotelRepository.findByAmenitiesAmenityId(anyInt())).thenReturn(hotelsByAmenity);

        List<Hotel> result = hotelService.getHotelsByAmenityId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for deleting a hotel.
     */
    @Test
    void testDeleteHotel() {
        when(hotelRepository.existsById(anyInt())).thenReturn(true);

        hotelService.deleteHotel(1);

        verify(hotelRepository, times(1)).deleteById(1);
    }

    /**
     * Test for checking if a hotel exists.
     */
    @Test
    void testExistsHotel() {
        when(hotelRepository.existsByNameAndLocationAndDescription(anyString(), anyString(), anyString())).thenReturn(true);

        boolean result = hotelService.existsHotel(hotel);

        assertTrue(result);
    }

    /**
     * Test for checking if a hotel exists by ID.
     */
    @Test
    void testExistsByHotelId() {
        when(hotelRepository.existsById(anyInt())).thenReturn(true);

        boolean result = hotelService.existsByHotelId(1);

        assertTrue(result);
    }

    /**
     * Test for searching hotels by amenity name.
     */
    @Test
    void testSearchByAmenityName() {
        List<Hotel> hotelsByAmenity = new ArrayList<>();
        hotelsByAmenity.add(hotel);

        when(hotelRepository.findByAmenitiesNameContainingIgnoreCase(anyString())).thenReturn(hotelsByAmenity);

        List<Hotel> result = hotelService.searchByAmenityName("WiFi");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * Test for preparing a hotel for save by associating amenities.
     */
    @Test
    void testPrepareHotelForSave() {
        List<Integer> amenityIds = new ArrayList<>();
        amenityIds.add(1);

        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findAllById(anyList())).thenReturn(amenities);

        Hotel result = hotelService.prepareHotelForSave(hotel, amenityIds);

        assertNotNull(result);
        assertEquals(1, result.getAmenities().size());
    }

    /**
     * Test for getting all amenities.
     */
    @Test
    void testGetAllAmenities() {
        List<Amenity> amenities = new ArrayList<>();
        amenities.add(amenity);

        when(amenityRepository.findAll()).thenReturn(amenities);

        List<Amenity> result = hotelService.getAllAmenities();

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}


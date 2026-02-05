package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.HotelService;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HotelServiceImpl implements HotelService {

    @Autowired
    private HotelRepository hotelRepository;  // Repository for managing Hotel entities

    @Autowired
    private AmenityRepository amenityRepository;  // Repository for managing Amenity entities

    /**
     * Save a hotel entity to the database.
     *
     * @param hotel the Hotel entity to be saved
     */
    @Override
    public void saveHotel(Hotel hotel) {
        hotelRepository.save(hotel);
    }

    /**
     * Retrieve a list of all hotels.
     *
     * @return List of Hotel entities
     */
    @Override
    public List<Hotel> getAllHotels() {
    	List<Hotel> hotels = hotelRepository.findAll();
        return hotels;
    }

    /**
     * Retrieve a hotel by its ID.
     *
     * @param id the ID of the hotel
     * @return Hotel entity or null if not found
     */
    @Override
    public Hotel getHotelById(int id) {
        Optional<Hotel> hotel = hotelRepository.findById(id);
        return hotel.orElse(null);
    }

    /**
     * Retrieve hotels associated with a specific amenity ID.
     *
     * @param amenityId the ID of the amenity
     * @return List of Hotel entities associated with the given amenity
     */
    @Override
    public List<Hotel> getHotelsByAmenityId(int amenityId) {
    	List<Hotel> hotelByAmenityId = hotelRepository.findByAmenitiesAmenityId(amenityId);
        return hotelByAmenityId;
//      return hotelRepository.getHotelsByAmenityId(amenityId);
    }

    /**
     * Delete a hotel entity by its ID.
     *
     * @param hotelId the ID of the hotel to be deleted
     */
    @Override
    public void deleteHotel(int hotelId) {
        hotelRepository.deleteById(hotelId);
    }

    /**
     * Check if a hotel with the given name, location, and description already exists.
     *
     * @param hotel the Hotel entity to check
     * @return true if the hotel exists, false otherwise
     */
    @Override
    public boolean existsHotel(Hotel hotel) {
        return hotelRepository.existsByNameAndLocationAndDescription(hotel.getName(), hotel.getLocation(), hotel.getDescription());
    }

    /**
     * Check if a hotel exists by its ID.
     *
     * @param hotelId the ID of the hotel
     * @return true if the hotel exists, false otherwise
     */
    @Override
    public boolean existsByHotelId(int hotelId) {
        return hotelRepository.existsById(hotelId);
    }

    /**
     * Search for hotels by the name of their amenities.
     *
     * @param name the name of the amenity to search for
     * @return List of Hotel entities that have amenities containing the given name
     */
    @Override
    public List<Hotel> searchByAmenityName(String name) {
    	List<Hotel> hotelByAmenityName = hotelRepository.findByAmenitiesNameContainingIgnoreCase(name);
        return hotelByAmenityName;
    }

    /**
     * Prepare a hotel entity for saving by associating it with selected amenities.
     *
     * @param hotel the Hotel entity to be prepared
     * @param amenityIds list of amenity IDs to associate
     * @return the prepared Hotel entity
     */
    //For HotelController (Frontend)
    @Override
    public Hotel prepareHotelForSave(Hotel hotel, List<Integer> amenityIds) {
        List<Amenity> selectedAmenities = amenityIds != null && !amenityIds.isEmpty() ? new ArrayList<>(amenityRepository.findAllById(amenityIds)) : new ArrayList<>();
        hotel.setAmenities(selectedAmenities);
        return hotel;
    }

    /**
     * Retrieve a list of all amenities.
     *
     * @return List of Amenity entities
     */
    //For HotelController (Frontend)
    @Override
    public List<Amenity> getAllAmenities() {
    	List<Amenity> amenities = amenityRepository.findAll();
        return amenities;
    }

}

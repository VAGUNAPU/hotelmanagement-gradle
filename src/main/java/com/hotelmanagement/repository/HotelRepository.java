package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on Hotel entities.
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Integer> {

     /**
      * Find hotels that have a specific amenity by the amenity's ID.
      *
      * @param amenityId The ID of the amenity.
      * @return A list of hotels that have the specified amenity.
      */
     List<Hotel> findByAmenitiesAmenityId(int amenityId);

     /**
      * Check if a hotel with the given name, location, and description exists.
      *
      * @param name        The name of the hotel.
      * @param location    The location of the hotel.
      * @param description The description of the hotel.
      * @return true if a hotel with the given name, location, and description exists, false otherwise.
      */
     boolean existsByNameAndLocationAndDescription(String name, String location, String description);

     /**
      * Count the total number of hotels.
      *
      * @return The total number of hotels.
      */
     long count();

     /**
      * Find hotels with amenities whose name contains the given substring, ignoring case.
      *
      * @param name The substring to search for in amenity names.
      * @return A list of hotels with amenities containing the specified substring.
      */
     List<Hotel> findByAmenitiesNameContainingIgnoreCase(String name);
}

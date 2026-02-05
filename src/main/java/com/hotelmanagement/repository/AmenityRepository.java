package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on Amenity entities.
 */
@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Integer> {

    /**
     * Find amenities associated with a specific hotel by the hotel's ID.
     *
     * @param hotelId The ID of the hotel.
     * @return A list of amenities associated with the specified hotel.
     */
    List<Amenity> findByHotelsHotelId(int hotelId);

    /**
     * Find amenities associated with a specific room by the room's ID.
     *
     * @param roomId The ID of the room.
     * @return A list of amenities associated with the specified room.
     */
    List<Amenity> findByRoomsRoomId(int roomId);

    /**
     * Check if an amenity with the given name and description exists.
     *
     * @param name        The name of the amenity.
     * @param description The description of the amenity.
     * @return true if an amenity with the given name and description exists, false otherwise.
     */
    boolean existsByNameAndDescription(String name, String description);

    /**
     * Count the total number of amenities.
     *
     * @return The total number of amenities.
     */
    long count();
}

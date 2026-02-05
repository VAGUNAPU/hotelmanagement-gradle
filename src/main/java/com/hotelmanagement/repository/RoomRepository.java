package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on Room entities.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

    /**
     * Find rooms based on their availability status and room type.
     *
     * @param isAvailable  The availability status of the rooms (e.g., 0 for unavailable, 1 for available).
     * @param roomtypeId   The ID of the room type.
     * @return A list of rooms that match the specified availability status and room type ID.
     */
    List<Room> getRoomsByIsAvailableAndRoomTypeRoomTypeId(short isAvailable, int roomtypeId);

    /**
     * Find rooms based on the location of amenities associated with them.
     *
     * @param location The location to search for.
     * @return A list of rooms with amenities located in the specified location.
     */
    List<Room> findByAmenitiesHotelsLocation(String location);

    /**
     * Find rooms based on the ID of the amenities associated with them.
     *
     * @param amenityId The ID of the amenity to search for.
     * @return A list of rooms with the specified amenity ID.
     */
    List<Room> findByAmenitiesAmenityId(int amenityId);

    /**
     * Check if a room with the specified room number exists.
     *
     * @param roomNumber The room number to check for existence.
     * @return true if a room with the given room number exists, false otherwise.
     */
    boolean existsByRoomNumber(int roomNumber);

    /**
     * Check if a room with the specified room number and room type exists.
     *
     * @param roomNumber The room number to check for existence.
     * @param roomType   The room type to check for existence.
     * @return true if a room with the given room number and room type exists, false otherwise.
     */
    boolean existsByRoomNumberAndRoomType(int roomNumber, RoomType roomType);

    /**
     * Count the total number of rooms.
     *
     * @return The total number of rooms.
     */
    long count();

    /**
     * Count the number of rooms with the specified availability status.
     *
     * @param isAvailable The availability status of the rooms (e.g., 0 for unavailable, 1 for available).
     * @return The number of rooms with the specified availability status.
     */
    int countByIsAvailable(short isAvailable);

    /**
     * Find rooms based on the name of the amenities associated with them, ignoring case.
     *
     * @param name The substring to search for in amenity names.
     * @return A list of rooms with amenities containing the specified substring in their names.
     */
    List<Room> findByAmenitiesNameContainingIgnoreCase(String name);
}

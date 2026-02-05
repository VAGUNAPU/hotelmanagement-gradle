package com.hotelmanagement.repository;

import com.hotelmanagement.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for performing CRUD operations on RoomType entities.
 */
@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {

    /**
     * Check if a room type with the specified name, description, and maximum occupancy exists.
     *
     * @param typeName      The name of the room type.
     * @param description   The description of the room type.
     * @param maxOccupancy  The maximum occupancy of the room type.
     * @return true if a room type with the given name, description, and maximum occupancy exists, false otherwise.
     */
    boolean existsByTypeNameAndDescriptionAndMaxOccupancy(String typeName, String description, int maxOccupancy);
}

package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.RoomTypeService;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.RoomTypeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomTypeServiceImpl implements RoomTypeService {

    @Autowired
    private RoomTypeRepository roomTypeRepository;  // Repository for managing RoomType entities

    /**
     * Save or update a RoomType entity.
     *
     * @param roomType The RoomType entity to be saved
     */
    @Override
    public void saveRoomType(RoomType roomType) {
        roomTypeRepository.save(roomType);  // Save the RoomType entity to the database
    }

    /**
     * Retrieve all RoomType entities.
     *
     * @return List of all RoomType entities
     */
    @Override
    public List<RoomType> getAllRoomTypes() {
    	List<RoomType> roomTypes = roomTypeRepository.findAll();
        return roomTypes;  // Fetch all RoomType entities from the database
    }

    /**
     * Find a RoomType entity by its ID.
     *
     * @param id The ID of the RoomType entity
     * @return The RoomType entity if found, or null if not found
     */
    @Override
    public RoomType findRoomTypeById(int id) {
        Optional<RoomType> roomType = roomTypeRepository.findById(id);  // Find RoomType by ID
        return roomType.orElse(null);  // Return the RoomType entity or null if not found
    }

    /**
     * Delete a RoomType entity by its ID.
     *
     * @param id The ID of the RoomType entity to be deleted
     */
    @Override
    public void deleteRoomTypeById(int id) {
        roomTypeRepository.deleteById(id);  // Delete the RoomType entity from the database
    }

    /**
     * Check if a RoomType entity exists with the given attributes.
     *
     * @param roomType The RoomType entity with attributes to check
     * @return true if the RoomType exists, false otherwise
     */
    @Override
    public boolean existsRoomType(RoomType roomType) {
        return roomTypeRepository.existsByTypeNameAndDescriptionAndMaxOccupancy(
                roomType.getTypeName(), roomType.getDescription(), roomType.getMaxOccupancy());
        // Check for existence of RoomType with the given attributes
    }

    /**
     * Check if a RoomType entity exists by its ID.
     *
     * @param id The ID of the RoomType entity
     * @return true if the RoomType exists, false otherwise
     */
    @Override
    public boolean existsRoomTypeById(int id) {
        return roomTypeRepository.existsById(id);  // Check for existence of RoomType by ID
    }
}

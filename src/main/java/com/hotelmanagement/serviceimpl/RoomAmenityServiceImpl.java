package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.RoomAmenityService;
import com.hotelmanagement.dto.RoomAmenityDTO;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.RoomRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomAmenityServiceImpl implements RoomAmenityService {

    @Autowired
    private RoomRepository roomRepository;  // Repository for managing Room entities
    @Autowired
    private AmenityRepository amenityRepository;  // Repository for managing Amenity entities

    /**
     * Save an amenity to a room.
     *
     * @param roomAmenityDTO Data Transfer Object containing room and amenity IDs
     * @return true if the amenity was successfully added to the room, false otherwise
     */
    @Override
    @Transactional
    public boolean saveRoomAmenity(RoomAmenityDTO roomAmenityDTO) {
        // Find the Room entity by its ID
        Room room = roomRepository.findById(roomAmenityDTO.getRoomId()).orElse(null);

        // Find the Amenity entity by its ID
        Amenity amenity = amenityRepository.findById(roomAmenityDTO.getAmenityId()).orElse(null);

        // Check if both Room and Amenity entities exist
        if (room != null && amenity != null) {
            // Check if the amenity is not already associated with the room
            if (!room.getAmenities().contains(amenity)) {
                // Add the amenity to the room
                room.addAmenity(amenity);

                // Save the updated room entity
                roomRepository.save(room);

                return true;  // Indicate successful addition
            }
        }

        return false;  // Indicate failure (either room or amenity not found or amenity already present)
    }
}

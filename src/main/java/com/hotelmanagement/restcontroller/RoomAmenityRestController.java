package com.hotelmanagement.restcontroller;

import com.hotelmanagement.dto.RoomAmenityDTO;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.RoomAmenityService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * REST Controller for handling Room Amenity-related operations in the Hotel Management System.
 * This controller provides functionality for managing the associations between rooms and amenities.
 *
 * The `RoomAmenity` entity serves as a junction table for the many-to-many relationship between
 * `Room` and `Amenity`. Each `RoomAmenity` record represents an association where a room can
 * have multiple amenities, and an amenity can be associated with multiple rooms.
 *
 * The controller handles requests for adding new room amenities and ensures that the constraints
 * of the junction table are respected. It provides endpoints for creating new room-amenity
 * associations and handles scenarios where an association might already exist.
 */
@RestController
@RequestMapping("/api/roomamenity")
public class RoomAmenityRestController {

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(RoomAmenityRestController.class);

    @Autowired
    private RoomAmenityService roomAmenityService;

    /**
     * Add a new Room Amenity.
     *
     * @param roomAmenityDTO Data Transfer Object for Room Amenity
     * @throws com.hotelmanagement.exception.CustomException if the room amenity already exists
     */
    @PostMapping("/post")
    @Operation(summary = "Post Room Amenity")
    public void addRoomAmenity(@RequestBody RoomAmenityDTO roomAmenityDTO) throws CustomException {
        logger.info("Adding new room amenity: {}", roomAmenityDTO);
        boolean isAdded = roomAmenityService.saveRoomAmenity(roomAmenityDTO);
        if (!isAdded) {
            logger.error("Room amenity already exists: {}", roomAmenityDTO);
            throw new CustomException("ADDFAILS", "Room Amenity already exists");
        }
        logger.info("Room amenity added successfully: {}", roomAmenityDTO);
        throw new CustomException("POSTSUCCESS", "Room Amenity added successfully");
    }
}

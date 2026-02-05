package com.hotelmanagement.restcontroller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.AmenityService;
import com.hotelmanagement.validation.ValidId;

import io.swagger.v3.oas.annotations.Operation;

/**
 * REST Controller for handling Amenity-related operations in the Hotel Management System.
 * This controller provides CRUD operations for managing amenities associated with both
 * hotels and rooms.
 *
 * The Amenity entity is linked to the Hotel entity via a junction table called `HotelAmenity`,
 * representing a many-to-many relationship where multiple hotels can have multiple amenities,
 * and vice versa.
 *
 * Similarly, the Amenity entity is linked to the Room entity via a junction table called `RoomAmenity`,
 * representing a many-to-many relationship where multiple rooms can have multiple amenities,
 * and vice versa.
 * The controller handles requests for retrieving amenities by hotel ID and room ID, creating,
 * updating, and deleting amenities, ensuring that the business logic is appropriately followed
 * for managing these relationships.
 */
@RestController
@RequestMapping("/api/amenity")
public class AmenityRestController {

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(AmenityRestController.class);

    @Autowired
    private AmenityService amenityService;

    /**
     * Get all amenities.
     *
     * @return List of all amenities
     * @throws com.hotelmanagement.exception.CustomException if the list is empty
     */
    @GetMapping("/all")
    @Operation(summary = "Get all amenities")
    public List<Amenity> getAll() throws CustomException {
        logger.info("Fetching all amenities");
        List<Amenity> amenities = amenityService.getAllAmenities();
        if (amenities.isEmpty()) {
            logger.error("Amenity list is empty");
            throw new CustomException("GETALLFAILS", "Amenity list is empty");
        }
        return amenities;
    }

    /**
     * Get amenity by ID.
     *
     * @param amenity_id Amenity ID
     * @return Amenity object
     * @throws com.hotelmanagement.exception.CustomException if the amenity doesn't exist
     */
    @GetMapping("/{amenity_id}")
    @Operation(summary = "Get amenity by Amenity ID")
    public Amenity getAmenityById(@PathVariable @ValidId String amenity_id) throws CustomException {
        logger.info("Fetching amenity by ID: {}", amenity_id);
        Amenity amenity = amenityService.getAmenityById(Integer.parseInt(amenity_id));
        if (amenity != null) {
            return amenity;
        } else {
            logger.error("Amenity with ID {} doesn't exist", amenity_id);
            throw new CustomException("GETFAILS", "Amenity doesn't exist");
        }
    }

    /**
     * Get amenities by Hotel ID.
     *
     * @param hotel_id Hotel ID
     * @return List of amenities associated with the hotel
     * @throws com.hotelmanagement.exception.CustomException if no amenities are found
     */
    @GetMapping("/hotel/{hotel_id}")
    @Operation(summary = "Get amenities by Hotel id")
    public List<Amenity> getAmenitiesByHotel(@PathVariable @ValidId String hotel_id) throws CustomException {
        logger.info("Fetching amenities by Hotel ID: {}", hotel_id);
        List<Amenity> amenitiesByHotelId = amenityService.getAmenitiesByHotelId(Integer.parseInt(hotel_id));
        if (amenitiesByHotelId.isEmpty()) {
            logger.error("No amenities found with Hotel ID {}", hotel_id);
            throw new CustomException("GETALLFAILS", "Amenity not found with given hotel id");
        }
        return amenitiesByHotelId;
    }

    /**
     * Get amenities by Room ID.
     *
     * @param room_id Room ID
     * @return List of amenities associated with the room
     * @throws com.hotelmanagement.exception.CustomException if no amenities are found
     */
    @GetMapping("/room/{room_id}")
    @Operation(summary = "Get amenity by Room id")
    public List<Amenity> getAmenitiesByRoom(@PathVariable @ValidId String room_id) throws CustomException {
        logger.info("Fetching amenities by Room ID: {}", room_id);
        List<Amenity> amenitiesByRoomId = amenityService.getAmenitiesByRoomId(Integer.parseInt(room_id));
        if (amenitiesByRoomId.isEmpty()) {
            logger.error("No amenities found with Room ID {}", room_id);
            throw new CustomException("GETALLFAILS", "Amenity not found with given room id");
        }
        return amenitiesByRoomId;
    }

    /**
     * Create a new amenity.
     *
     * @param amenity Amenity object
     * @throws com.hotelmanagement.exception.CustomException if the amenity already exists
     */
    @PostMapping("/post")
    @Operation(summary = "Post Amenity")
    public void createAmenity(@RequestBody Amenity amenity) throws CustomException {
        logger.info("Creating a new amenity: {}", amenity);
        amenity.setAmenityId(0);
        if (amenityService.existsAmenity(amenity)) {
            logger.error("Amenity already exists: {}", amenity);
            throw new CustomException("ADDFAILS", "Amenity already exists");
        }
        amenityService.saveAmenity(amenity);
        logger.info("Amenity created successfully: {}", amenity);
        throw new CustomException("POSTSUCCESS", "Amenity added successfully");
    }

    /**
     * Update an existing amenity.
     *
     * @param amenity Amenity object
     * @param amenity_id Amenity ID
     * @return Updated Amenity object
     * @throws com.hotelmanagement.exception.CustomException if the amenity doesn't exist
     */
    @PutMapping("/update/{amenity_id}")
    @Operation(summary = "Update amenity")
    public Amenity updateAmenity(@RequestBody Amenity amenity, @PathVariable @ValidId String amenity_id) throws CustomException {
        logger.info("Updating amenity with ID: {}", amenity_id);
        int amenityId = Integer.parseInt(amenity_id);
        amenity.setAmenityId(amenityId);
        if (!amenityService.existsAmenityById(amenityId)) {
            logger.error("Amenity doesn't exist with ID {}", amenityId);
            throw new CustomException("UPDTFAILS", "Amenity doesn't exist");
        }
        amenityService.saveAmenity(amenity);
        logger.info("Amenity updated successfully: {}", amenity);
        throw new CustomException("UPDATESUCCESS", "Amenity updated successfully");
    }

    /**
     * Delete an amenity by ID.
     *
     * @param amenity_id Amenity ID
     * @throws com.hotelmanagement.exception.CustomException if the amenity doesn't exist
     */
    @DeleteMapping("/{amenity_id}")
    @Operation(summary = "Delete amenity")
    public void deleteAmenity(@PathVariable @ValidId String amenity_id) throws CustomException {
        logger.info("Deleting amenity with ID: {}", amenity_id);
        int amenityId = Integer.parseInt(amenity_id);
        boolean amenityExists = amenityService.existsAmenityById(amenityId);
        if (!amenityExists) {
            logger.error("Amenity doesn't exist with ID {}", amenityId);
            throw new CustomException("DLTFAILS", "Amenity doesn't exist");
        }
        amenityService.deleteAmenity(amenityId);
        logger.info("Amenity deleted successfully with ID: {}", amenityId);
        throw new CustomException("DELETESUCCESS", "Amenity deleted successfully");
    }
}

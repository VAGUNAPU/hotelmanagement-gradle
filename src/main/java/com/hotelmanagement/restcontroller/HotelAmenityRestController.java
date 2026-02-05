package com.hotelmanagement.restcontroller;

import com.hotelmanagement.dto.HotelAmenityDTO;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.HotelAmenityService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * REST Controller for handling Hotel Amenity-related operations in the Hotel Management System.
 * This controller provides operations for managing the associations between hotels and amenities.
 *
 * The `HotelAmenity` entity represents the junction table that connects the `Hotel` and `Amenity` entities,
 * establishing a many-to-many relationship. In this relationship, a hotel can have multiple amenities,
 * and an amenity can be associated with multiple hotels.
 *
 * The controller handles requests for adding new hotel amenity associations, ensuring that
 * business rules are enforced, such as preventing duplicate entries in the junction table.
 */
@RestController
@RequestMapping("/api/hotelamenity")
public class HotelAmenityRestController {

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(HotelAmenityRestController.class);

    @Autowired
    private HotelAmenityService hotelAmenityService;

    /**
     * Add a new Hotel Amenity.
     *
     * @param hotelAmenityDTO Data Transfer Object for Hotel Amenity
     * @throws com.hotelmanagement.exception.CustomException if the hotel amenity already exists
     */
    @PostMapping("/post")
    @Operation(summary = "Post Hotel Amenity")
    public void addHotelAmenity(@RequestBody HotelAmenityDTO hotelAmenityDTO) throws CustomException {
        logger.info("Adding new hotel amenity: {}", hotelAmenityDTO);
        boolean isAdded = hotelAmenityService.saveHotelAmenity(hotelAmenityDTO);
        if (!isAdded) {
            logger.error("Hotel amenity already exists: {}", hotelAmenityDTO);
            throw new CustomException("ADDFAILS", "Hotel amenity already exists");
        }
        logger.info("Hotel amenity added successfully: {}", hotelAmenityDTO);
        throw new CustomException("POSTSUCCESS", "Hotel amenity added successfully");
    }
}

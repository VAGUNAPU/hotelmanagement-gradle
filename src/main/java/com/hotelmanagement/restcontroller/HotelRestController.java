package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.HotelService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for handling Hotel-related operations in the Hotel Management System.
 * This controller provides CRUD operations for managing hotels.
 *
 * The Hotel entity is linked to the Amenity entity via a junction table,
 * representing a many-to-many relationship where multiple hotels can have
 * multiple amenities, and vice versa.
 */
@RestController
@RequestMapping("/api/hotels")
public class HotelRestController {

    private static final Logger logger = LoggerFactory.getLogger(HotelRestController.class);

    @Autowired
    private HotelService hotelService;

    /**
     * Retrieves all hotels from the system.
     *
     * @return A list of all hotels.
     * @throws com.hotelmanagement.exception.CustomException if no hotels are found, triggering an error with the message "Hotel list is empty".
     *
     * This endpoint is typically used to display a list of all available hotels in the system.
     */
    @GetMapping("/all")
    @Operation(summary = "Get all hotels")
    public List<Hotel> getAllHotels() throws CustomException {
        logger.info("Attempting to retrieve all hotels.");
        List<Hotel> hotels = hotelService.getAllHotels();
        if (hotels.isEmpty()) {
            logger.warn("Hotel list is empty.");
            throw new CustomException("GETALLFAILS", "Hotel list is empty");
        }
        logger.info("Successfully retrieved {} hotels.", hotels.size());
        return hotels;
    }

    /**
     * Retrieves a hotel by its unique hotel ID.
     *
     * @param hotel_id The ID of the hotel to be retrieved (validated using @ValidId).
     * @return The Hotel object corresponding to the provided ID.
     * @throws com.hotelmanagement.exception.CustomException if the hotel does not exist, triggering an error with the message "Hotel doesn't exist".
     *
     * This method is used to fetch the details of a single hotel.
     */
    @GetMapping("/{hotel_id}")
    @Operation(summary = "Get hotel by Hotel Id")
    public Hotel getHotel(@PathVariable @ValidId String hotel_id) throws CustomException {
        logger.info("Attempting to retrieve hotel with ID: {}", hotel_id);
        Hotel hotel = hotelService.getHotelById(Integer.parseInt(hotel_id));
        if (hotel != null) {
            logger.info("Hotel found: {}", hotel);
            return hotel;
        } else {
            logger.warn("Hotel with ID {} doesn't exist.", hotel_id);
            throw new CustomException("GETFAILS", "Hotel doesn't exist");
        }
    }

    /**
     * Retrieves a list of hotels that provide a specific amenity.
     *
     * @param amenity_id The ID of the amenity to filter hotels by (validated using @ValidId).
     * @return A list of hotels offering the specified amenity.
     * @throws com.hotelmanagement.exception.CustomException if no hotels with the specified amenity are found,
     *         triggering an error with the message "Hotel list is empty".
     *
     * This method is useful for users searching for hotels that offer a particular service or amenity.
     */
    @GetMapping("/amenity/{amenity_id}")
    @Operation(summary = "Get hotels by Amenity Id")
    public List<Hotel> getHotelsByAmenityId(@PathVariable @ValidId String amenity_id) throws CustomException {
        logger.info("Attempting to retrieve hotels with Amenity ID: {}", amenity_id);
        List<Hotel> hotels = hotelService.getHotelsByAmenityId(Integer.parseInt(amenity_id));
        if (hotels.isEmpty()) {
            logger.warn("No hotels found with Amenity ID: {}", amenity_id);
            throw new CustomException("GETALLFAILS", "Hotel list is empty");
        }
        logger.info("Successfully retrieved {} hotels with Amenity ID: {}", hotels.size(), amenity_id);
        return hotels;
    }

    /**
     * Adds a new hotel to the system.
     *
     * @param hotel The Hotel object to be added. The ID is set to 0 to ensure it's a new entry.
     * @throws com.hotelmanagement.exception.CustomException if the hotel already exists,
     *         triggering an error with the message "Hotel already exists".
     *
     * This method is used for adding new hotels to the system. If a hotel with the same attributes already exists,
     * the operation will be aborted with an appropriate error.
     */
    @PostMapping("/post")
    @Operation(summary = "Post hotel")
    public void createHotel(@RequestBody Hotel hotel) throws CustomException {
        logger.info("Attempting to create a new hotel: {}", hotel);
        hotel.setHotelId(0); // Ensure a new hotel is created instead of updating an existing one.
        if (hotelService.existsHotel(hotel)) {
            logger.warn("Hotel already exists: {}", hotel);
            throw new CustomException("ADDFAILS", "Hotel already exists");
        }
        hotelService.saveHotel(hotel);
        logger.info("Successfully added hotel: {}", hotel);
        throw new CustomException("POSTSUCCESS", "Hotel added successfully");
    }

    /**
     * Updates the details of an existing hotel.
     *
     * @param hotel_id The ID of the hotel to update (validated using @ValidId).
     * @param hotel The Hotel object with updated details.
     * @return The updated Hotel object.
     * @throws com.hotelmanagement.exception.CustomException if the hotel with the given ID does not exist,
     *         triggering an error with the message "Hotel doesn't exist".
     *
     * This method allows updating the details of an existing hotel. If the hotel ID does not exist,
     * the update operation will not proceed, and an error will be raised.
     */
    @PutMapping("/update/{hotel_id}")
    @Operation(summary = "Update hotel")
    public Hotel updateHotel(@PathVariable @ValidId String hotel_id, @RequestBody Hotel hotel) throws CustomException {
        logger.info("Attempting to update hotel with ID: {}", hotel_id);
        int hotelId = Integer.parseInt(hotel_id);
        hotel.setHotelId(hotelId); // Ensure the correct hotel is updated.
        if (!hotelService.existsByHotelId(hotelId)) {
            logger.warn("Hotel with ID {} doesn't exist.", hotel_id);
            throw new CustomException("UPDTFAILS", "Hotel doesn't exist");
        }
        hotelService.saveHotel(hotel);
        logger.info("Successfully updated hotel: {}", hotel);
        throw new CustomException("UPDATESUCCESS", "Hotel updated successfully");
    }

    /**
     * Deletes a hotel from the system based on its ID.
     *
     * @param hotel_id The ID of the hotel to delete (validated using @ValidId).
     * @throws com.hotelmanagement.exception.CustomException if the hotel with the given ID does not exist,
     *         triggering an error with the message "Hotel doesn't exist".
     *
     * This method removes a hotel from the system. If the specified hotel ID is invalid or does not exist,
     * the deletion process will be halted with an appropriate error message.
     */
    @DeleteMapping("/delete/{hotel_id}")
    @Operation(summary = "Delete hotel")
    public void deleteHotel(@PathVariable @ValidId String hotel_id) throws CustomException {
        logger.info("Attempting to delete hotel with ID: {}", hotel_id);
        int hotelId = Integer.parseInt(hotel_id);
        if (!hotelService.existsByHotelId(hotelId)) {
            logger.warn("Hotel with ID {} doesn't exist.", hotel_id);
            throw new CustomException("DLTFAILS", "Hotel doesn't exist");
        }
        hotelService.deleteHotel(hotelId);
        logger.info("Successfully deleted hotel with ID: {}", hotel_id);
        throw new CustomException("DELETESUCCESS", "Hotel deleted successfully");
    }
}
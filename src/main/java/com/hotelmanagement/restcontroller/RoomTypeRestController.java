package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.RoomTypeService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RoomTypeRestController is a REST controller that handles HTTP requests related to RoomType operations
 * in the hotel management system. It provides endpoints for retrieving, creating, updating, and deleting RoomTypes.
 *
 * This controller uses RoomTypeService for business logic and validation. Custom exceptions are thrown
 * in case of failure scenarios, such as when a RoomType does not exist or already exists.
 *
 * Logger is used to record the flow of requests and responses for better traceability.
 */
@RestController
@RequestMapping("/api/RoomType")
public class RoomTypeRestController {

    // Logger for the RoomTypeRestController
    private static final Logger logger = LoggerFactory.getLogger(RoomTypeRestController.class);

    @Autowired
    private RoomTypeService roomTypeService;

    /**
     * Get RoomType by RoomType ID.
     *
     * @param RoomType_id The ID of the RoomType to retrieve.
     * @return The RoomType object if found.
     * @throws com.hotelmanagement.exception.CustomException If the RoomType does not exist.
     */
    @GetMapping("/{RoomType_id}")
    @Operation(summary = "Get roomtype by RoomType id")
    public RoomType getRoomType(@PathVariable @ValidId String RoomType_id) throws CustomException {
        logger.info("Received request to get RoomType with id: {}", RoomType_id);
        RoomType roomType = roomTypeService.findRoomTypeById(Integer.parseInt(RoomType_id));
        if (roomType == null) {
            logger.error("RoomType retrieval failed: RoomType with id: {} not found", RoomType_id);
            throw new CustomException("GETFAILS", "Room type not found");
        }
        logger.info("RoomType with id: {} retrieved successfully", RoomType_id);
        return roomType;
    }

    /**
     * Create a new RoomType.
     *
     * @param roomType The RoomType object to be created.
     * @throws com.hotelmanagement.exception.CustomException If the RoomType already exists.
     */
    @PostMapping("/post")
    @Operation(summary = "Post roomtype")
    public void createRoomType(@RequestBody RoomType roomType) throws CustomException {
        logger.info("Received request to create RoomType: {}", roomType);
        roomType.setRoomTypeId(0);  // Setting RoomType ID to 0 for new RoomType creation
        if (roomTypeService.existsRoomType(roomType)) {
            logger.error("RoomType creation failed: RoomType already exists");
            throw new CustomException("ADDFAILS", "Room Type already exists");
        }
        roomTypeService.saveRoomType(roomType);
        logger.info("RoomType created successfully: {}", roomType);
        throw new CustomException("POSTSUCCESS", "Room Type added successfully");
    }

    /**
     * Update an existing RoomType.
     *
     * @param roomType The RoomType object with updated values.
     * @param RoomType_id The ID of the RoomType to update.
     * @throws com.hotelmanagement.exception.CustomException If the RoomType does not exist.
     */
    @PutMapping("/update/{RoomType_id}")
    @Operation(summary = "Update roomtype")
    public void updateRoomType(@RequestBody RoomType roomType, @PathVariable @ValidId String RoomType_id) throws CustomException {
        logger.info("Received request to update RoomType with id: {}", RoomType_id);
        roomType.setRoomTypeId(Integer.parseInt(RoomType_id));
        if (roomTypeService.existsRoomType(roomType)) {
            logger.error("RoomType update failed: RoomType with id: {} does not exist", RoomType_id);
            throw new CustomException("UPDTFAILS", "Room Type does not exist");
        }
        roomTypeService.saveRoomType(roomType);
        logger.info("RoomType with id: {} updated successfully", RoomType_id);
        throw new CustomException("UPDATESUCCESS", "Room Type updated successfully");
    }

    /**
     * Delete a RoomType by RoomType ID.
     *
     * @param RoomType_id The ID of the RoomType to delete.
     * @throws com.hotelmanagement.exception.CustomException If the RoomType does not exist.
     */
    @DeleteMapping("/delete/{RoomType_id}")
    @Operation(summary = "Delete roomtype")
    public void deleteRoomType(@PathVariable @ValidId String RoomType_id) throws CustomException {
        logger.info("Received request to delete RoomType with id: {}", RoomType_id);
        int roomTypeId = Integer.parseInt(RoomType_id);
        if (!roomTypeService.existsRoomTypeById(roomTypeId)) {
            logger.error("RoomType deletion failed: RoomType with id: {} does not exist", RoomType_id);
            throw new CustomException("DLTFAILS", "Room type doesn't exist");
        }
        roomTypeService.deleteRoomTypeById(roomTypeId);
        logger.info("RoomType with id: {} deleted successfully", RoomType_id);
        throw new CustomException("DELETESUCCESS", "Room type deleted successfully");
    }
}
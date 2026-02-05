package com.hotelmanagement.restcontroller;

import com.hotelmanagement.entity.Room;
import com.hotelmanagement.exception.CustomException;
import com.hotelmanagement.service.RoomService;
import com.hotelmanagement.validation.ValidId;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * REST Controller for handling Room-related operations in the Hotel Management System.
 * This controller provides CRUD operations for managing rooms and their associations with other entities.
 *
 * The `Room` entity is connected to the `Amenity` entity via a junction table called `RoomAmenity`,
 * representing a many-to-many relationship where multiple rooms can have multiple amenities,
 * and an amenity can be associated with multiple rooms.
 *
 * The `Room` entity is also associated with the `RoomType` entity, which categorizes rooms
 * based on their type, such as standard, deluxe, etc.
 *
 * Additionally, the `Room` entity is linked to the `Reservation` entity, representing bookings made by guests.
 * This relationship facilitates the management of room availability and guest reservations.
 *
 * The controller handles requests for creating, retrieving, updating, and deleting rooms,
 * as well as retrieving rooms based on location, amenities, availability, and room types,
 * ensuring that business rules are enforced for these operations.
 */
@RestController
@RequestMapping("/api")
public class RoomRestController {

    // Logger for the RoomRestController
    private static final Logger logger = LoggerFactory.getLogger(RoomRestController.class);

    @Autowired
    private RoomService roomService;

    /**
     * Create a new Room.
     *
     * @param room The Room object to be created.
     * @throws com.hotelmanagement.exception.CustomException If the room already exists.
     */
    @PostMapping("/rooms/post")
    @Operation(summary = "Post room")
    public void createRoom(@RequestBody Room room) throws CustomException {
        logger.info("Received request to create Room: {}", room);
        room.setRoomId(0);  // Setting room ID to 0 for new Room creation
        if (roomService.existsRoom(room)) {
            logger.error("Room creation failed: Room already exists");
            throw new CustomException("ADDFAILS", "Room already exists");
        }
        roomService.saveRoom(room);
        logger.info("Room created successfully: {}", room);
        throw new CustomException("POSTSUCCESS", "Room added successfully");
    }

    /**
     * Get all rooms.
     *
     * @return A list of all rooms.
     * @throws com.hotelmanagement.exception.CustomException If the room list is empty.
     */
    @GetMapping("/room/all")
    @Operation(summary = "Get all rooms")
    public List<Room> getAllRooms() throws CustomException {
        logger.info("Received request to get all rooms");
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            logger.error("Room list retrieval failed: No rooms found");
            throw new CustomException("GETALLFAILS", "Room list is empty");
        }
        logger.info("Room list retrieved successfully");
        return rooms;
    }

    /**
     * Get room by room ID.
     *
     * @param room_id The ID of the room to retrieve.
     * @return The Room object if found.
     * @throws com.hotelmanagement.exception.CustomException If the room does not exist.
     */
    @GetMapping("/room/{room_id}")
    @Operation(summary = "Get room by Room Id")
    public Room getRoom(@PathVariable @ValidId String room_id) throws CustomException {
        logger.info("Received request to get Room with id: {}", room_id);
        Room room = roomService.getRoomById(Integer.parseInt(room_id));
        if (room == null) {
            logger.error("Room retrieval failed: Room with id: {} does not exist", room_id);
            throw new CustomException("GETFAILS", "Room doesn't exist");
        }
        logger.info("Room with id: {} retrieved successfully", room_id);
        return room;
    }

    /**
     * Get available rooms by RoomType ID.
     *
     * @param roomTypeId The RoomType ID to filter rooms.
     * @return A list of available rooms.
     * @throws com.hotelmanagement.exception.CustomException If the room list is empty.
     */
    @GetMapping("/rooms/available/{roomTypeId}")
    @Operation(summary = "Get all available rooms by RoomType id")
    public List<Room> getAvailableRooms(@PathVariable @ValidId String roomTypeId) throws CustomException {
        logger.info("Received request to get available rooms by RoomType id: {}", roomTypeId);
        List<Room> rooms = roomService.getRoomsByAvailableRoomByRoomType(Integer.parseInt(roomTypeId));
        if (rooms.isEmpty()) {
            logger.error("Room list retrieval failed: No available rooms found for RoomType id: {}", roomTypeId);
            throw new CustomException("GETALLFAILS", "Room list is empty");
        }
        logger.info("Available rooms for RoomType id: {} retrieved successfully", roomTypeId);
        return rooms;
    }

    /**
     * Get rooms by location.
     *
     * @param location The location to filter rooms.
     * @return A list of rooms by location.
     * @throws com.hotelmanagement.exception.CustomException If the room list is empty.
     */
    @GetMapping("/rooms/location/{location}")
    @Operation(summary = "Get Rooms by location")
    public List<Room> getRoomsByLocation(@PathVariable String location) throws CustomException {
        logger.info("Received request to get rooms by location: {}", location);
        List<Room> rooms = roomService.getRoomsByLocation(location);
        if (rooms.isEmpty()) {
            logger.error("Room list retrieval failed: No rooms found for location: {}", location);
            throw new CustomException("GETALLFAILS", "Room list is empty");
        }
        logger.info("Rooms for location: {} retrieved successfully", location);
        return rooms;
    }

    /**
     * Get rooms by Amenity ID.
     *
     * @param amenityId The Amenity ID to filter rooms.
     * @return A list of rooms by Amenity ID.
     * @throws com.hotelmanagement.exception.CustomException If the room list is empty.
     */
    @GetMapping("/rooms/amenities/{amenityId}")
    @Operation(summary = "Get Rooms by Amenity Id")
    public List<Room> getRoomsByAmenities(@PathVariable @ValidId String amenityId) throws CustomException {
        logger.info("Received request to get rooms by Amenity id: {}", amenityId);
        List<Room> rooms = roomService.getRoomsByAmenityId(Integer.parseInt(amenityId));
        if (rooms.isEmpty()) {
            logger.error("Room list retrieval failed: No rooms found for Amenity id: {}", amenityId);
            throw new CustomException("GETALLFAILS", "Room list is empty");
        }
        logger.info("Rooms for Amenity id: {} retrieved successfully", amenityId);
        return rooms;
    }

    /**
     * Update an existing room.
     *
     * @param room_id The ID of the room to update.
     * @param room The Room object with updated values.
     * @throws com.hotelmanagement.exception.CustomException If the room does not exist.
     */
    @PutMapping("/room/update/{room_id}")
    @Operation(summary = "Update room")
    public void updateRoom(@PathVariable @ValidId String room_id, @RequestBody Room room) throws CustomException {
        logger.info("Received request to update Room with id: {}", room_id);
        int roomId = Integer.parseInt(room_id);
        room.setRoomId(roomId);
        if (roomService.existsByRoomId(roomId)) {
            logger.error("Room update failed: Room with id: {} does not exist", room_id);
            throw new CustomException("UPDTFAILS", "Room does not exist");
        }
        roomService.saveRoom(room);
        logger.info("Room with id: {} updated successfully", room_id);
        throw new CustomException("UPDATESUCCESS", "Room updated successfully");
    }

    /**
     * Delete a room by room ID.
     *
     * @param room_id The ID of the room to delete.
     * @throws com.hotelmanagement.exception.CustomException If the room does not exist.
     */
    @DeleteMapping("/room/delete/{room_id}")
    @Operation(summary = "Delete room")
    public void deleteRoom(@PathVariable @ValidId String room_id) throws CustomException {
        logger.info("Received request to delete Room with id: {}", room_id);
        int roomId = Integer.parseInt(room_id);
        if (roomService.existsByRoomId(roomId)) {
            logger.error("Room deletion failed: Room with id: {} does not exist", room_id);
            throw new CustomException("DLTFAILS", "Room doesn't exist");
        }
        roomService.deleteRoomById(roomId);
        logger.info("Room with id: {} deleted successfully", room_id);
        throw new CustomException("DELETESUCCESS", "Room deleted successfully");
    }
}
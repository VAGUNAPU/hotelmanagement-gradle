package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.RoomService;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.repository.RoomTypeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoomServiceImpl implements RoomService {
    @Autowired
    private RoomRepository roomRepository;  // Repository for managing Room entities
    @Autowired
    private RoomTypeRepository roomTypeRepository;  // Repository for managing RoomType entities
    @Autowired
    private AmenityRepository amenityRepository;  // Repository for managing Amenity entities

    /**
     * Save a Room entity to the database.
     *
     * @param room Room entity to be saved
     */
    @Override
    public void saveRoom(Room room) {
        roomRepository.save(room);  // Save the Room entity
    }

    /**
     * Retrieve all Room entities from the database.
     *
     * @return List of all Room entities
     */
    @Override
    public List<Room> getAllRooms() {
    	List<Room> rooms = roomRepository.findAll();
        return rooms;  // Retrieve all Room entities
    }

    /**
     * Retrieve a Room entity by its ID.
     *
     * @param id ID of the Room entity to be retrieved
     * @return Room entity with the specified ID, or null if not found
     */
    @Override
    public Room getRoomById(int id) {
        Optional<Room> room = roomRepository.findById(id);  // Find Room entity by ID
        return room.orElse(null);  // Return Room entity or null if not found
    }

    /**
     * Retrieve rooms that are available and belong to a specific RoomType.
     *
     * @param roomTypeId ID of the RoomType to filter by
     * @return List of available Room entities of the specified RoomType
     */
    @Override
    public List<Room> getRoomsByAvailableRoomByRoomType(int roomTypeId) {
        short isAvailable = 1;  // 1 indicates that the room is available
        List<Room> availableRooms = roomRepository.getRoomsByIsAvailableAndRoomTypeRoomTypeId(isAvailable, roomTypeId);
        return availableRooms;  // Retrieve available rooms by RoomType
    }

    /**
     * Retrieve rooms based on the location specified in the amenities.
     *
     * @param location Location to filter rooms by
     * @return List of Room entities located at the specified location
     */
    @Override
    public List<Room> getRoomsByLocation(String location) {
    	List<Room> roomsByLocation = roomRepository.findByAmenitiesHotelsLocation(location);
        return roomsByLocation;  // Retrieve rooms by location via amenities
    }

    /**
     * Retrieve rooms that have a specific amenity.
     *
     * @param amenityId ID of the Amenity to filter rooms by
     * @return List of Room entities that include the specified amenity
     */
    @Override
    public List<Room> getRoomsByAmenityId(int amenityId) {
    	List<Room> roomsByAmenityId = roomRepository.findByAmenitiesAmenityId(amenityId);
        return roomsByAmenityId;  // Retrieve rooms by amenity ID
    }

    /**
     * Delete a Room entity by its ID.
     *
     * @param id ID of the Room entity to be deleted
     */
    @Override
    public void deleteRoomById(int id) {
        roomRepository.deleteById(id);  // Delete Room entity by ID
    }

    /**
     * Check if a Room entity exists in the database with the same room number and room type.
     *
     * @param room Room entity to check for existence
     * @return true if the Room exists, false otherwise
     */
    @Override
    public boolean existsRoom(Room room) {
        return roomRepository.existsByRoomNumberAndRoomType(room.getRoomNumber(), room.getRoomType());  // Check for existence
    }

    /**
     * Check if a Room entity exists in the database by its ID.
     *
     * @param id ID of the Room entity to check for existence
     * @return true if the Room exists, false otherwise
     */
    @Override
    public boolean existsByRoomId(int id) {
        return !roomRepository.existsById(id);  // Check for existence by ID
    }

    /**
     * Check if a Room entity exists in the database by its room number.
     *
     * @param roomNumber Room number to check for existence
     * @return true if the Room exists, false otherwise
     */
    @Override
    public boolean existsByRoomNumber(int roomNumber) {
        return !roomRepository.existsByRoomNumber(roomNumber);  // Check for existence by room number
    }

    /**
     * Prepare a Room entity for saving by setting its RoomType and amenities.
     *
     * @param room Room entity to be prepared
     * @param roomTypeId ID of the RoomType to be set
     * @param amenityIds List of Amenity IDs to be set
     * @return Prepared Room entity
     */
    //For Room Controller(Frontend)
    @Override
    public Room prepareRoomForSave(Room room, int roomTypeId, List<Integer> amenityIds) {
        RoomType roomType = roomTypeRepository.findById(roomTypeId).orElse(null);  // Find RoomType entity by ID
        room.setRoomType(roomType);  // Set RoomType

        List<Amenity> selectedAmenities = amenityIds != null && !amenityIds.isEmpty() ? new ArrayList<>(amenityRepository.findAllById(amenityIds)) : new ArrayList<>();
        room.setAmenities(selectedAmenities);  // Set amenities

        return room;  // Return prepared Room entity
    }

    /**
     * Retrieve all RoomType entities from the database.
     *
     * @return List of all RoomType entities
     */
    //For Room Controller(Frontend)
    @Override
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();  // Retrieve all RoomType entities
    }

    /**
     * Retrieve all Amenity entities from the database.
     *
     * @return List of all Amenity entities
     */
    //For Room Controller(Frontend)
    @Override
    public List<Amenity> getAllAmenities() {
    	List<Amenity> allAmenities = amenityRepository.findAll();
        return allAmenities;  // Retrieve all Amenity entities
    }

    /**
     * Search for rooms by the name of amenities.
     *
     * @param name Name of the amenity to search for
     * @return List of Room entities that have amenities with names containing the specified name
     */
    //For Room Controller(Frontend)
    @Override
    public List<Room> searchByAmenityName(String name) {
    	List<Room> roomsByAmenityName = roomRepository.findByAmenitiesNameContainingIgnoreCase(name);
        return roomsByAmenityName;  // Search rooms by amenity name
    }
}

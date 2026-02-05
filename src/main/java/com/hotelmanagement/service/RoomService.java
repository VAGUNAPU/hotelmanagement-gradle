package com.hotelmanagement.service;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;

import java.util.List;
public interface RoomService {
    void saveRoom(Room room);
    List<Room> getAllRooms();
    Room getRoomById(int id);
    List<Room> getRoomsByAvailableRoomByRoomType(int roomTypeId);
    List<Room> getRoomsByLocation(String location);
    List<Room> getRoomsByAmenityId(int amenityId);
    void deleteRoomById(int id);
    Room prepareRoomForSave(Room room, int roomTypeId, List<Integer> amenityIds);
    List<RoomType> getAllRoomTypes();
    List<Amenity> getAllAmenities();
    boolean existsRoom(Room room);
    boolean existsByRoomId(int id);
    boolean existsByRoomNumber(int roomNumber);
    List<Room> searchByAmenityName(String name);
}

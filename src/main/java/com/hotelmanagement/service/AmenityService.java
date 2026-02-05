package com.hotelmanagement.service;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.Room;

import java.util.*;

public interface AmenityService {
    List<Amenity> getAllAmenities();
    Amenity getAmenityById(int id);
    List<Amenity> getAmenitiesByHotelId(int hotelId);
    List<Amenity> getAmenitiesByRoomId(int roomId);
    void saveAmenity(Amenity amenity);
    void deleteAmenity(int id);
    Amenity prepareAmenityForSave(Amenity amenity, List<Integer> hotels, List<Integer> rooms);
    List<Hotel> getAllHotels();
    List<Room> getAllRooms();
    boolean existsAmenity(Amenity amenity);
    boolean existsAmenityById(int amenityId);
}

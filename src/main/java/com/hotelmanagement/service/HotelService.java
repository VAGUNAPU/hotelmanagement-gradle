package com.hotelmanagement.service;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;

import java.util.*;

public interface HotelService {
    void saveHotel(Hotel hotel);
    List<Hotel> getAllHotels();
    Hotel getHotelById(int id);
    List<Hotel> getHotelsByAmenityId(int amenityId);
    void deleteHotel(int hotelId);
    Hotel prepareHotelForSave(Hotel hotel, List<Integer> amenityIds);
    List<Amenity> getAllAmenities();
    boolean existsHotel(Hotel hotel);
    boolean existsByHotelId(int hotelId);
    List<Hotel> searchByAmenityName(String name);
}

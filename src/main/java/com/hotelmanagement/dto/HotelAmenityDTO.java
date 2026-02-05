package com.hotelmanagement.dto;

/**
 * Data Transfer Object for associating amenities with hotels.
 * Contains the IDs of the hotel and amenity to establish a relationship.
 */
public class HotelAmenityDTO {
    private int hotelId;  // ID of the hotel
    private int amenityId;  // ID of the amenity

    public int getHotelId() {
        return hotelId;
    }

    public void setHotelId(int hotelId) {
        this.hotelId = hotelId;
    }

    public int getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(int amenityId) {
        this.amenityId = amenityId;
    }
}

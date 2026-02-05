package com.hotelmanagement.dto;

/**
 * Data Transfer Object for associating amenities with rooms.
 * Contains the IDs of the room and amenity to establish a relationship.
 */
public class RoomAmenityDTO {
    private int roomId;  // ID of the room
    private int amenityId;  // ID of the amenity

    public int getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(int amenityId) {
        this.amenityId = amenityId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }
}

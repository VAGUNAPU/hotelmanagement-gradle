package com.hotelmanagement.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.List;
 
/**
* Entity class representing a RoomType in a hotel.
*/
@Entity
@Table(name="roomtype")
public class RoomType {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_type_id")
    private int roomTypeId;
 
    @NotBlank(message = "is required")
    @Column(name="type_name")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "RoomType  must only contain alphabetic characters")
    private String typeName;
 
    @NotBlank(message = "is required")
    @Column(name="description")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Description must only contain alphabetic characters")
    private String description;
 
    @Min(value = 1, message = "Must be greater than 1")
    @Column(name = "max_occupancy")
    private int maxOccupancy;
 
    @NotNull(message = "is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Column(name="price_per_night")
    private BigDecimal pricePerNight;
 
    /**
     * One-to-Many relationship with Room.
     * Each room type can be associated with multiple rooms.
     */
    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Room> rooms;
 
    public RoomType() {
    }
 
    public List<Room> getRooms() {
        return rooms;
    }
 
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }
 
    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }
 
    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }
 
    public int getMaxOccupancy() {
        return maxOccupancy;
    }
 
    public void setMaxOccupancy(int maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }
 
    public String getDescription() {
        return description;
    }
 
    public void setDescription(String description) {
        this.description = description;
    }
 
    public String getTypeName() {
        return typeName;
    }
 
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
 
    public int getRoomTypeId() {
        return roomTypeId;
    }
 
    public void setRoomTypeId(int roomTypeId) {
        this.roomTypeId = roomTypeId;
    }
}
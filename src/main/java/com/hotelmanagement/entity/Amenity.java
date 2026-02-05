package com.hotelmanagement.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;
 
/**
* Entity class representing an Amenity.
*/
@Entity
@Table(name = "amenity")
public class Amenity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "amenity_id")
    private int amenityId;
 
    @NotBlank(message = "Name is required")
    @Column(name = "name")
    private String name;
 
    @NotBlank(message = "Description is required")
    @Column(name = "description")
    //@Pattern(regexp = "^[A-Za-z ]+$", message = " Description must only contain alphabetic characters")
    private String description;
 
    /**
     * Many-to-Many relationship with Hotel.
     * Fetch type is lazy and cascading operations are specified.
     */
    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinTable(
            name = "hotelamenity",
            joinColumns = @JoinColumn(name = "amenity_id"),
            inverseJoinColumns = @JoinColumn(name = "hotel_id")
    )
    @JsonIgnore
    private List<Hotel> hotels = new ArrayList<>();
 
    /**
     * Many-to-Many relationship with Room.
     * Fetch type is lazy and cascading operations are specified.
     */
    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {CascadeType.DETACH, CascadeType.MERGE,
                    CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(
            name = "roomamenity",
            joinColumns = @JoinColumn(name = "amenity_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    @JsonIgnore
    private List<Room> rooms = new ArrayList<>();
 
    public Amenity() {
    }
 
    public int getAmenityId() {
        return amenityId;
    }
 
    public void setAmenityId(int amenityId) {
        this.amenityId = amenityId;
    }
 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public String getDescription() {
        return description;
    }
 
    public void setDescription(String description) {
        this.description = description;
    }
 
    public List<Hotel> getHotels() {
        return hotels;
    }
 
    public void setHotels(List<Hotel> hotels) {
        this.hotels = hotels;
    }
 
    public List<Room> getRooms() {
        return rooms;
    }
 
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }
 
}
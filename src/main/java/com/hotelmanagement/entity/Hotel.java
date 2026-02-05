package com.hotelmanagement.entity;
 
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
 
/**
* Entity class representing a Hotel.
*/
@Entity
@Table(name = "hotel")
public class Hotel {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hotel_id")
    private int hotelId;
 
    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Hotel name must only contain alphabetic characters")
    @Column(name = "name")
    private String name;
 
    @NotBlank(message = "Location is required")
    @Column(name = "location")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Location must only contain alphabetic characters")
    private String location;
 
    @NotBlank(message = "Description is required")
    @Column(name = "description")
    @Pattern(regexp = "^[A-Za-z .]+$", message = "Description must only contain alphabetic characters and periods")
    private String description;
 
    /**
     * Many-to-Many relationship with Amenity.
     * Fetch type is lazy and cascading operations are specified.
     */
    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinTable(
            name = "hotelamenity",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    private List<Amenity> amenities = new ArrayList<>();
 
    public Hotel() {
    }
 
    public int getHotelId() {
        return hotelId;
    }
 
    public void setHotelId(int hotelId) {
        this.hotelId = hotelId;
    }
 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public String getLocation() {
        return location;
    }
 
    public void setLocation(String location) {
        this.location = location;
    }
 
    public String getDescription() {
        return description;
    }
 
    public void setDescription(String description) {
        this.description = description;
    }
 
    public List<Amenity> getAmenities() {
        return amenities;
    }
 
    public void setAmenities(List<Amenity> amenities) {
        this.amenities = amenities;
    }
 
    /**
     * Adds an amenity to the hotel's list of amenities and vice versa.
     *
     * @param amenity The amenity to be added.
     */
    public void addAmenity(Amenity amenity) {
        this.amenities.add(amenity);
        amenity.getHotels().add(this);
    }
 
}
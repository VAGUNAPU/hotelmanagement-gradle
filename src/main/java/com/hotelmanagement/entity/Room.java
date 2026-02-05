package com.hotelmanagement.entity;
 
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
 
import java.util.ArrayList;
import java.util.List;
 
/**
* Entity class representing a Room in a hotel.
*/
@Entity
@Table(name="room")
public class Room {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private int roomId;
 
    @NotNull(message="is required")
    @Column(name="room_number", unique = true)
    @Min(value = 100, message = "Room number must be at least 100")
    @Max(value = 999, message = "Room number must not exceed 999")
    private int roomNumber;
 
    @NotNull(message = "is required")
    @Column(name = "is_available")
    @Min(0)
    @Max(1)
    private short isAvailable;
 
    /**
     * Many-to-One relationship with RoomType.
     * Each room is associated with one room type.
     */
    @ManyToOne
    @JoinColumn(name="room_type_id")
    private RoomType roomType;
 
    /**
     * One-to-Many relationship with Reservation.
     * Each room can have multiple reservations.
     */
    @OneToMany(mappedBy = "room", cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.REMOVE})
    private List<Reservation> reservations = new ArrayList<>();
 
    /**
     * Many-to-Many relationship with Amenity.
     * Each room can have multiple amenities, and each amenity can be associated with multiple rooms.
     */
    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinTable(
            name= "roomamenity",
            joinColumns = @JoinColumn(name= "room_id"),
            inverseJoinColumns= @JoinColumn(name= "amenity_id")
    )
    private List<Amenity> amenities = new ArrayList<>();
 
    public Room() {
    }
 
    public int getRoomId() {
        return roomId;
    }
 
    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }
 
    public int getRoomNumber() {
        return roomNumber;
    }
 
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }
 
    public short getIsAvailable() {
        return isAvailable;
    }
 
    public void setIsAvailable(short available) {
        isAvailable = available;
    }
 
    public RoomType getRoomType() {
        return roomType;
    }
 
    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }
 
    public List<Reservation> getReservations() {
        return reservations;
    }
 
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
 
    public List<Amenity> getAmenities() {
        return amenities;
    }
 
    public void setAmenities(List<Amenity> amenities) {
        this.amenities = amenities;
    }
 
    /**
     * Adds an amenity to this room and updates the amenity's room list.
     *
     * @param amenity The amenity to be added.
     */
    public void addAmenity(Amenity amenity) {
        this.amenities.add(amenity);
        amenity.getRooms().add(this);
    }
}
package com.hotelmanagement.serviceimpl;

import com.hotelmanagement.service.HotelAmenityService;
import com.hotelmanagement.dto.HotelAmenityDTO;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HotelAmenityServiceImpl implements HotelAmenityService {

    @Autowired
    private HotelRepository hotelRepository;  // Repository for managing Hotel entities
    @Autowired
    private AmenityRepository amenityRepository;  // Repository for managing Amenity entities

    @Autowired
    public HotelAmenityServiceImpl(HotelRepository hotelRepository, AmenityRepository amenityRepository) {
        this.hotelRepository = hotelRepository;
        this.amenityRepository = amenityRepository;
    }

    /**
     * Save a hotel-amenity association based on the provided HotelAmenityDTO.
     *
     * @param hotelAmenityDTO DTO containing hotel ID and amenity ID
     * @return true if the association was successfully created, false otherwise
     */
    @Override
    @Transactional
    public boolean saveHotelAmenity(HotelAmenityDTO hotelAmenityDTO) {
//        Optional<Hotel> hotelSearch = hotelRepository.findById(hotelAmenityDTO.getHotelId());
//        if (hotelSearch.isEmpty()) {
//            throw new CustomException("ADDFAILS", "Hotel doesn't exist");
//        }
//
//        Optional<Amenity> amenitySearch = amenityRepository.findById(hotelAmenityDTO.getAmenityId());
//        if (amenitySearch.isEmpty()) {
//            throw new CustomException("ADDFAILS", "Amenity doesn't exist");
//        }

        // Retrieve Hotel and Amenity entities by their IDs from the DTO
        Hotel hotel = hotelRepository.findById(hotelAmenityDTO.getHotelId()).orElse(null);
        Amenity amenity = amenityRepository.findById(hotelAmenityDTO.getAmenityId()).orElse(null);

        // Check if both Hotel and Amenity exist
        if (hotel != null && amenity != null) {
            // Add the Amenity to the Hotel if it is not already associated
            if (!hotel.getAmenities().contains(amenity)) {
                hotel.addAmenity(amenity);  // Update the Hotel with the new Amenity
                hotelRepository.save(hotel);  // Save the updated Hotel entity
                return true;  // Successfully added the amenity
            }
        }
        return false;  // Either Hotel or Amenity was not found, or the amenity was already associated
    }

}

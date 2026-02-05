package com.hotelmanagement.serviceimpl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotelmanagement.dto.HomePageDTO;
import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelRepository;
import com.hotelmanagement.repository.PaymentRepository;
import com.hotelmanagement.repository.ReservationRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.service.HomeService;

@Service
public class HomeServiceImpl implements HomeService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private AmenityRepository amenityRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public HomePageDTO getHomePageData() {
        HomePageDTO homePageDTO = new HomePageDTO();

        // Occupancy Overview
        // Count total number of rooms
        long totalRooms = roomRepository.count();
        // Count number of occupied rooms
        long occupiedRooms = roomRepository.countByIsAvailable((short) 0);
        // Count number of available rooms
        long availableRooms = roomRepository.countByIsAvailable((short) 1);
        // Calculate occupancy rate as a percentage
        double occupancyRate = (double) occupiedRooms / totalRooms * 100;

        // Set the data into the HomePageDTO
        homePageDTO.setTotalRooms((int) totalRooms);
        homePageDTO.setOccupiedRooms((int) occupiedRooms);
        homePageDTO.setAvailableRooms((int) availableRooms);
        homePageDTO.setOccupancyRate(String.format("%.2f", occupancyRate));

        // Current date to be used for check-ins, check-outs, and new reservations
        LocalDate today = LocalDate.now();
        Date date = java.sql.Date.valueOf(today);

        // Count today's check-ins and check-outs
        homePageDTO.setCheckIns(reservationRepository.countByCheckInDate(date));
        homePageDTO.setCheckOuts(reservationRepository.countByCheckOutDate(date));

        // Count new reservations with check-in date today or in the future
        homePageDTO.setNewReservations(reservationRepository.countByCheckInDateGreaterThanEqual(date));

        // Count pending payments
        homePageDTO.setPendingPayments(paymentRepository.countByPaymentStatus("PENDING"));

        // Formatting dates as strings within the service layer for recent reservations
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        homePageDTO.setRecentReservations(
                reservationRepository.findTop5ByOrderByCheckInDateDesc()
                        .stream()
                        .peek(reservation -> {
                            try {
                                // Format check-in and check-out dates
                                reservation.setCheckInDate(dateFormat.parse(dateFormat.format(reservation.getCheckInDate())));
                                reservation.setCheckOutDate(dateFormat.parse(dateFormat.format(reservation.getCheckOutDate())));
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                        })
                        .collect(Collectors.toList())
        );

        // Prepare entity counts map
        Map<String,Integer> entityCounts = new HashMap<>();
        entityCounts.put("Hotels", (int) hotelRepository.count());
        entityCounts.put("Reservations", (int) reservationRepository.count());
        entityCounts.put("Amenities", (int) amenityRepository.count());
        entityCounts.put("Rooms", (int) totalRooms);
        homePageDTO.setEntityCounts(entityCounts);

        return homePageDTO;
    }
}

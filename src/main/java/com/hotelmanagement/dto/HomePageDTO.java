package com.hotelmanagement.dto;

import com.hotelmanagement.entity.Reservation;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object used for the homepage view.
 * Contains summary statistics and recent reservation data to be displayed on the homepage.
 */
public class HomePageDTO {
    private int totalRooms;  // Total number of rooms in the hotel
    private int occupiedRooms;  // Number of rooms currently occupied
    private int availableRooms;  // Number of rooms currently available
    private String occupancyRate;  // Percentage of rooms currently occupied
    private int checkIns;  // Number of check-ins that have occurred
    private int checkOuts;  // Number of check-outs that have occurred
    private int newReservations;  // Number of new reservations made
    private int pendingPayments;  // Number of payments that are pending
    private List<Reservation> recentReservations;  // List of recent reservations
    private Map<String, Integer> entityCounts;  // Map of counts for various entities (e.g., hotels, rooms, etc.)

    public int getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(int totalRooms) {
        this.totalRooms = totalRooms;
    }

    public int getOccupiedRooms() {
        return occupiedRooms;
    }

    public void setOccupiedRooms(int occupiedRooms) {
        this.occupiedRooms = occupiedRooms;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public void setAvailableRooms(int availableRooms) {
        this.availableRooms = availableRooms;
    }

    public String getOccupancyRate() {
        return occupancyRate;
    }

    public void setOccupancyRate(String occupancyRate) {
        this.occupancyRate = occupancyRate;
    }

    public int getCheckIns() {
        return checkIns;
    }

    public void setCheckIns(int checkIns) {
        this.checkIns = checkIns;
    }

    public int getCheckOuts() {
        return checkOuts;
    }

    public void setCheckOuts(int checkOuts) {
        this.checkOuts = checkOuts;
    }

    public int getNewReservations() {
        return newReservations;
    }

    public void setNewReservations(int newReservations) {
        this.newReservations = newReservations;
    }

    public int getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(int pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public List<Reservation> getRecentReservations() {
        return recentReservations;
    }

    public void setRecentReservations(List<Reservation> recentReservations) {
        this.recentReservations = recentReservations;
    }

    public Map<String, Integer> getEntityCounts() {
        return entityCounts;
    }

    public void setEntityCounts(Map<String, Integer> entityCounts) {
        this.entityCounts = entityCounts;
    }
}
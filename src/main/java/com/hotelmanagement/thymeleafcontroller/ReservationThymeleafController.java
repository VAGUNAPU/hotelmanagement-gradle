package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.service.ReservationService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for handling HTTP requests related to reservation operations.
 * Provides endpoints for listing, viewing details, adding, updating, deleting,
 * and searching for reservations.
 */
@Controller
@RequestMapping("/reservation")
public class ReservationThymeleafController {

    @Autowired
    private ReservationService reservationService;

    /**
     * Initialize custom editors for form data binding.
     * Trims leading and trailing whitespaces from string inputs.
     *
     * @param binder The data binder used for form data binding.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        binder.registerCustomEditor(String.class, stringTrimmerEditor);
    }

    /**
     * Handle GET requests to "/reservation/list" and return a view displaying a list of all reservations.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing reservations.
     */
    @GetMapping("/list")
    public String allReservation(Model model) {
        // Add list of reservations to the model
        model.addAttribute("reservations", reservationService.getAllReservations());
        // Return view name for listing reservations
        return "reservation/list-reservations";
    }

    /**
     * Handle GET requests to "/reservation/detail" to show details of a specific reservation.
     *
     * @param model         The model to be used by the view.
     * @param reservationId The ID of the reservation to display.
     * @return The view name for reservation detail.
     */
    @GetMapping("/detail")
    public String getAmenityById(Model model, @RequestParam("reservation_id") int reservationId) {
        // Add reservation details and hotel names to the model
        model.addAttribute("reservation", reservationService.getReservationById(reservationId));
        model.addAttribute("hotelNames", reservationService.getHotelsByReservationId(reservationId));
        // Return view name for reservation detail
        return "reservation/reservation-detail";
    }

    /**
     * Handle GET requests to "/reservation/add" to display the form for adding a new reservation.
     *
     * @param model The model to be used by the view.
     * @return The view name for adding a reservation.
     */
    @GetMapping("/add")
    public String add(Model model) {
        // Add an empty Reservation object to the model
        Reservation reservation = new Reservation();
        model.addAttribute("reservation", reservation);
        // Add list of rooms and hotel names to the model
        model.addAttribute("rooms", reservationService.getAllRooms());
        model.addAttribute("hotelNames", reservationService.getHotelNamesByRoomId());
        // Return view name for the add form
        return "reservation/reservation-form";
    }

    /**
     * Handle POST requests to "/reservation/save" to save a new or updated reservation.
     * Validates the input data and saves the reservation if no errors are found.
     *
     * @param reservation     The reservation to save.
     * @param bindingResult   The result of binding form data to the Reservation object.
     * @param model           The model to be used by the view.
     * @return The redirect URL for the reservation list or the form view if validation errors exist.
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("reservation") Reservation reservation,
                       BindingResult bindingResult, Model model) {
        // Check if a room is selected
        if (reservation.getRoom() == null) {
            bindingResult.rejectValue("room", "error.reservation", "Please select a room.");
        }

        // If there are validation errors, return to the form with error messages
        if (bindingResult.hasErrors()) {
            model.addAttribute("rooms", reservationService.getAllRooms());
            model.addAttribute("hotelNames", reservationService.getHotelNamesByRoomId());
            return "reservation/reservation-form";
        }

        // Prepare and save the reservation, including payment and review IDs if available
        @Valid Payment payment = reservation.getPayment();
        int paymentId = payment != null ? payment.getPaymentId() : 0;
        int reviewId = reservation.getReview() != null ? reservation.getReview().getReviewId() : 0;
        reservationService.saveReservation(reservationService.prepareReservationForSave(reservation, paymentId, reviewId));
        // Redirect to the list of reservations after saving
        return "redirect:/reservation/list";
    }

    /**
     * Handle GET requests to "/reservation/update" to display the form for updating a specific reservation.
     *
     * @param reservationId The ID of the reservation to update.
     * @param model         The model to be used by the view.
     * @return The view name for updating a reservation.
     */
    @GetMapping("/update")
    public String update(@RequestParam("reservation_id") int reservationId, Model model) {
        // Add reservation details and list of rooms and hotel names to the model
        model.addAttribute("reservation", reservationService.getReservationById(reservationId));
        model.addAttribute("rooms", reservationService.getAllRooms());
        model.addAttribute("hotelNames", reservationService.getHotelNamesByRoomId());
        // Return view name for the update form
        return "reservation/reservation-form";
    }

    /**
     * Handle GET requests to "/reservation/delete" to delete a specific reservation.
     *
     * @param reservationId The ID of the reservation to delete.
     * @return The redirect URL for the reservation list.
     */
    @GetMapping("/delete")
    public String deleteReservation(@RequestParam("reservation_id") int reservationId) {
        // Delete the reservation by ID
        reservationService.deleteReservationById(reservationId);
        // Redirect to the list of reservations after deletion
        return "redirect:/reservation/list";
    }

    /**
     * Display the search page for reservations.
     *
     * @param model The model to be used by the view.
     * @return The view name for searching reservations.
     */
    @GetMapping("/search")
    public String searchPage(Model model) {
        // Return view name for search reservations page
        return "reservation/search-reservations";
    }

    /**
     * Handle GET requests to "/reservation/search-results" to display search results
     * for reservations based on the search criteria.
     *
     * @param searchCriteria The criteria to search for reservations.
     * @param model          The model to be used by the view.
     * @return The view name for displaying search results.
     */
    @GetMapping("/search-results")
    public String searchResults(@RequestParam("searchCriteria") String searchCriteria, Model model) {
        // Search for reservations based on the search criteria
        List<Reservation> reservations = reservationService.searchReservations(searchCriteria);
        // Add search results to the model
        model.addAttribute("reservations", reservations);
        // Return view name for displaying search results
        return "reservation/search-reservations";
    }

    /**
     * Handle POST requests to "/reservation/update" to redirect to the update page
     * for a specific reservation based on its ID.
     *
     * @param reservationId The ID of the reservation to update.
     * @return The redirect URL for the reservation update form.
     */
    @PostMapping("/update")
    public String updateReservation(@RequestParam("reservationId") int reservationId) {
        // Redirect to the update page for the reservation
        return "redirect:/reservation/update?reservation_id=" + reservationId;
    }

    /**
     * Display the search page for reservations by room number.
     *
     * @param model The model to be used by the view.
     * @return The view name for searching reservations by room.
     */
    @GetMapping("/search-by-room")
    public String searchByRoomPage(Model model) {
        // Return view name for search by room page
        return "reservation/search-by-room";
    }

    /**
     * Handle GET requests to "/reservation/search-by-room-results" to display search results
     * for reservations based on the room number.
     *
     * @param roomNumber The room number to search for reservations.
     * @param model      The model to be used by the view.
     * @return The view name for displaying search results by room.
     */
    @GetMapping("/search-by-room-results")
    public String searchByRoomResults(@RequestParam("roomNumber") int roomNumber, Model model) {
        // Search for reservations based on the room number
        List<Reservation> reservations = reservationService.searchByRoomNumber(roomNumber);
        // Add search results to the model
        model.addAttribute("reservations", reservations);
        // Return view name for displaying search results by room
        return "reservation/search-by-room";
    }
}

package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.service.HotelService;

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
 * Controller for handling HTTP requests related to hotel operations.
 * Provides endpoints for listing, viewing details, adding, updating, and deleting hotels,
 * as well as searching for hotels by amenity.
 */
@Controller
@RequestMapping("/hotel")
public class HotelThymeleafController {

    @Autowired
    private HotelService hotelService;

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
     * Handle GET requests to "/hotel/list" and return a view displaying a list of all hotels.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing hotels.
     */
    @GetMapping("/list")
    public String allHotels(Model model) {
        // Add list of hotels to the model
        model.addAttribute("hotels", hotelService.getAllHotels());
        // Return view name for listing hotels
        return "hotel/list-hotels";
    }

    /**
     * Handle GET requests to "/hotel/detail" to show details of a specific hotel.
     *
     * @param model    The model to be used by the view.
     * @param hotelId  The ID of the hotel to display.
     * @return The view name for hotel detail.
     */
    @GetMapping("/detail")
    public String getHotelById(Model model, @RequestParam("hotel_id") int hotelId) {
        // Add hotel details to the model
        model.addAttribute("hotel", hotelService.getHotelById(hotelId));
        // Return view name for hotel detail
        return "hotel/hotel-detail";
    }

    /**
     * Handle GET requests to "/hotel/add" to display the form for adding a new hotel.
     *
     * @param model The model to be used by the view.
     * @return The view name for adding a hotel.
     */
    @GetMapping("/add")
    public String addHotel(Model model) {
        // Add an empty Hotel object to the model
        model.addAttribute("hotel", new Hotel());
        // Add list of amenities to the model
        model.addAttribute("amenities", hotelService.getAllAmenities());
        // Return view name for the add form
        return "hotel/hotel-form";
    }

    /**
     * Handle POST requests to "/hotel/save" to save a new or updated hotel.
     * Validates the input data and saves the hotel if no errors are found.
     *
     * @param hotel          The hotel to save.
     * @param bindingResult  The result of binding form data to the Hotel object.
     * @param model          The model to be used by the view.
     * @param amenityIds     The list of amenity IDs associated with the hotel.
     * @return The redirect URL for the hotel list or the form view if validation errors exist.
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("hotel") Hotel hotel,
                       BindingResult bindingResult, Model model,
                       @RequestParam(value = "amenities", required = false) List<Integer> amenityIds) {

        // Check if at least one amenity is selected
        if (amenityIds == null || amenityIds.isEmpty()) {
            bindingResult.rejectValue("amenities", "error.hotel", "Please select at least one amenity.");
        }

        // If there are validation errors, return to the form with error messages
        if(bindingResult.hasErrors()) {
            model.addAttribute("amenities", hotelService.getAllAmenities());
            return "hotel/hotel-form";
        }

        // Save the hotel with the selected amenities and redirect to the hotel list
        hotelService.saveHotel(hotelService.prepareHotelForSave(hotel, amenityIds));
        return "redirect:/hotel/list";
    }

    /**
     * Handle GET requests to "/hotel/update" to display the form for updating a specific hotel.
     *
     * @param hotelId The ID of the hotel to update.
     * @param model   The model to be used by the view.
     * @return The view name for updating a hotel.
     */
    @GetMapping("/update")
    public String update(@RequestParam("hotel_id") int hotelId, Model model) {
        // Add hotel details and list of amenities to the model
        model.addAttribute("hotel", hotelService.getHotelById(hotelId));
        model.addAttribute("amenities", hotelService.getAllAmenities());
        // Return view name for the update form
        return "hotel/hotel-form";
    }

    /**
     * Handle GET requests to "/hotel/delete" to delete a specific hotel.
     *
     * @param hotelId The ID of the hotel to delete.
     * @return The redirect URL for the hotel list.
     */
    @GetMapping("/delete")
    public String deleteHotel(@RequestParam("hotel_id") int hotelId) {
        // Delete the hotel by ID
        hotelService.deleteHotel(hotelId);
        // Redirect to the list of hotels after deletion
        return "redirect:/hotel/list";
    }

    /**
     * Display the search page for hotels by amenity name.
     *
     * @param model The model to be used by the view.
     * @return The view name for searching hotels by amenity.
     */
    @GetMapping("/search-by-amenity")
    public String searchByAmenityPage(Model model) {
        // Return view name for search by amenity page
        return "hotel/search-by-amenity";
    }

    /**
     * Handle GET requests to "/hotel/search-by-amenity-results" to display search results
     * for hotels based on the amenity name.
     *
     * @param name  The name of the amenity to search for.
     * @param model The model to be used by the view.
     * @return The view name for displaying search results.
     */
    @GetMapping("/search-by-amenity-results")
    public String searchByAmenityResults(@RequestParam("name") String name, Model model) {
        // Search for hotels based on the amenity name
        List<Hotel> hotels = hotelService.searchByAmenityName(name);
        // Add search results to the model
        model.addAttribute("hotels", hotels);
        // Return view name for displaying search results
        return "hotel/search-by-amenity";
    }
}

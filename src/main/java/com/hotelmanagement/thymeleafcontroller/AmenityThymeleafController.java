package com.hotelmanagement.thymeleafcontroller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.service.AmenityService;

import jakarta.validation.Valid;

/**
 * Controller for handling HTTP requests related to Amenity entities.
 * Provides functionality for listing, viewing details, adding, updating, and deleting amenities.
 */
@Controller
@RequestMapping("/amenity")
public class AmenityThymeleafController {

    @Autowired
    private AmenityService amenityService;

    /**
     * Configures data binding to trim leading and trailing whitespace from String inputs.
     *
     * @param binder The data binder for binding form data.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        binder.registerCustomEditor(String.class, stringTrimmerEditor);
    }

    /**
     * Displays a list of all amenities.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing amenities.
     */
    @GetMapping("/list")
    public String listAmenities(Model model) {
        model.addAttribute("amenities", amenityService.getAllAmenities());
        return "amenity/list-amenities";
    }

    /**
     * Displays the details of a specific amenity.
     *
     * @param amenityId The ID of the amenity to be displayed.
     * @param model     The model to be used by the view.
     * @return The view name for amenity details.
     */
    @GetMapping("/detail")
    public String getAmenityDetail(@RequestParam("amenity_id") int amenityId, Model model) {
        Amenity amenity = amenityService.getAmenityById(amenityId);
        model.addAttribute("amenity", amenity);
        return "amenity/amenity-detail";
    }

    /**
     * Shows the form for adding a new amenity.
     *
     * @param model The model to be used by the view.
     * @return The view name for the add form.
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("amenity", new Amenity());
        model.addAttribute("hotels", amenityService.getAllHotels());
        model.addAttribute("rooms", amenityService.getAllRooms());
        return "amenity/amenity-form";
    }

    /**
     * Handles form submission to save a new or updated amenity.
     *
     * @param amenity          The amenity entity to be saved.
     * @param bindingResult    The result of binding form data to the amenity entity.
     * @param model            The model to be used by the view.
     * @param hotelIds         List of selected hotel IDs.
     * @param roomIds          List of selected room IDs.
     * @return The redirect URL after saving the amenity.
     */
    @PostMapping("/save")
    public String saveAmenity(@Valid @ModelAttribute("amenity") Amenity amenity,
                              BindingResult bindingResult, Model model,
                              @RequestParam(value = "hotelIds", required = false) List<Integer> hotelIds,
                              @RequestParam(value = "roomIds", required = false) List<Integer> roomIds) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hotels", amenityService.getAllHotels());
            model.addAttribute("rooms", amenityService.getAllRooms());
            return "amenity/amenity-form";
        }

        amenityService.saveAmenity(amenityService.prepareAmenityForSave(amenity, hotelIds, roomIds));
        return "redirect:/amenity/list";
    }

    /**
     * Shows the form for updating an existing amenity.
     *
     * @param amenityId The ID of the amenity to be updated.
     * @param model     The model to be used by the view.
     * @return The view name for the update form.
     */
    @GetMapping("/update")
    public String showUpdateForm(@RequestParam("amenity_id") int amenityId, Model model) {
        model.addAttribute("amenity", amenityService.getAmenityById(amenityId));
        model.addAttribute("hotels", amenityService.getAllHotels());
        model.addAttribute("rooms", amenityService.getAllRooms());
        return "amenity/amenity-form";
    }

    /**
     * Handles the request to delete an amenity.
     *
     * @param amenityId The ID of the amenity to be deleted.
     * @return The redirect URL after deletion.
     */
    @GetMapping("/delete")
    public String deleteAmenity(@RequestParam("amenity_id") int amenityId) {
        amenityService.deleteAmenity(amenityId);
        return "redirect:/amenity/list";
    }
}

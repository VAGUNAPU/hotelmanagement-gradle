package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.RoomService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for handling HTTP requests related to room operations.
 * Provides endpoints for listing, viewing details, adding, updating, and deleting rooms.
 */
@Controller
@RequestMapping("/room")
public class RoomThymeleafController {

    @Autowired
    private RoomService roomService;

    /**
     * Initialize custom editors for form data binding.
     * Trims leading and trailing whitespaces from strings and converts short values.
     *
     * @param binder The WebDataBinder used for binding form data.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(short.class, new CustomNumberEditor(Short.class, true));
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        binder.registerCustomEditor(String.class, stringTrimmerEditor);
    }

    /**
     * Handle GET requests to "/room/list" and return a view displaying a list of all rooms.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing rooms.
     */
    @GetMapping("/list")
    public String allRooms(Model model) {
        model.addAttribute("rooms", roomService.getAllRooms());
        return "room/list-rooms";
    }

    /**
     * Handle GET requests to "/room/detail" to show details of a specific room.
     *
     * @param model   The model to be used by the view.
     * @param roomId  The ID of the room to display.
     * @return The view name for room detail.
     */
    @GetMapping("/detail")
    public String getRoomDetail(@RequestParam("room_id") int room_id, Model model) {
        Room room = roomService.getRoomById(room_id);
        
        // Ensure room and roomType are properly populated
        if (room != null && room.getRoomType() == null) {
            room.setRoomType(new RoomType()); // Or set a default value
        }
        
        model.addAttribute("room", room);
        return "room/room-detail";
    }

    /**
     * Handle GET requests to "/room/add" to display the form for adding a new room.
     *
     * @param model The model to be used by the view.
     * @return The view name for the add form.
     */
    @GetMapping("/add")
    public String add(Model model) {
        Room room = new Room();
        room.setIsAvailable((short) 1);
        model.addAttribute("room", room);
        model.addAttribute("roomTypes", roomService.getAllRoomTypes());
        model.addAttribute("amenities", roomService.getAllAmenities());
        return "room/room-form";
    }

    /**
     * Handle POST requests to "/room/save" to save a new or updated room.
     *
     * @param room          The room to save.
     * @param bindingResult The result of binding form data, used for validation errors.
     * @param model         The model to be used by the view.
     * @param amenityIds    The list of selected amenity IDs.
     * @return The redirect URL for the list of rooms.
     */
    @PostMapping("/save")
    public String save(@ModelAttribute("room") Room room, BindingResult bindingResult, Model model,
                       @RequestParam(value = "amenities", required = false) List<Integer> amenityIds) {

        // Validate room type selection
        if (room.getRoomType() == null) {
            bindingResult.rejectValue("roomType", "error.room", "Please select a room type.");
        }

        // Validate amenity selection
        if (amenityIds == null || amenityIds.isEmpty()) {
            bindingResult.rejectValue("amenities", "error.room", "Please select at least one amenity.");
        }

//        // Validate room number uniqueness
//        if (roomService.existsByRoomNumber(room.getRoomNumber())) {
//            bindingResult.rejectValue("roomNumber", "error.room", "Enter a correct room number/Room number already exists.");
//        }

        // If there are validation errors, re-add room types and amenities to the model
        if (bindingResult.hasErrors()) {
            model.addAttribute("roomTypes", roomService.getAllRoomTypes());
            model.addAttribute("amenities", roomService.getAllAmenities());
            return "room/room-form";
        }

        // Save the room and redirect to the list of rooms
        roomService.saveRoom(roomService.prepareRoomForSave(room, room.getRoomType().getRoomTypeId(), amenityIds));
        return "redirect:/room/list";
    }

    /**
     * Handle GET requests to "/room/update" to display the form for updating a specific room.
     *
     * @param roomId The ID of the room to update.
     * @param model  The model to be used by the view.
     * @return The view name for updating a room.
     */
    @GetMapping("/update")
    public String update(@RequestParam("room_id") int roomId, Model model) {
        model.addAttribute("room", roomService.getRoomById(roomId));
        model.addAttribute("roomTypes", roomService.getAllRoomTypes());
        model.addAttribute("amenities", roomService.getAllAmenities());
        return "room/room-form";
    }

    /**
     * Handle GET requests to "/room/delete" to delete a specific room.
     *
     * @param roomId The ID of the room to delete.
     * @return The redirect URL for the list of rooms.
     */
    @GetMapping("/delete")
    public String deleteRoom(@RequestParam("room_id") int roomId) {
        roomService.deleteRoomById(roomId);
        return "redirect:/room/list";
    }

    /**
     * Display the search page for rooms by amenity name.
     *
     * @param model The model to be used by the view.
     * @return The view name for searching by amenity.
     */
    @GetMapping("/search-by-amenity")
    public String searchByAmenityPage(Model model) {
        return "room/search-by-amenity";
    }

    /**
     * Handle GET requests to "/room/search-by-amenity-results" to display search results for rooms by amenity name.
     *
     * @param name  The name of the amenity to search for.
     * @param model The model to be used by the view.
     * @return The view name for search results by amenity.
     */
    @GetMapping("/search-by-amenity-results")
    public String searchByAmenityResults(@RequestParam("name") String name, Model model) {
        List<Room> rooms = roomService.searchByAmenityName(name);
        model.addAttribute("rooms", rooms);
        return "room/search-by-amenity";
    }
}

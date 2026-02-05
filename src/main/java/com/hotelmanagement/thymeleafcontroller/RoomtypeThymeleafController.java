package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.RoomTypeService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling HTTP requests related to room type operations.
 * Provides endpoints for listing, viewing details, adding, updating, and deleting room types.
 */
@Controller
@RequestMapping("/roomtype")
public class RoomtypeThymeleafController {

    @Autowired
    private RoomTypeService roomTypeService;

    /**
     * Initialize custom editors for form data binding.
     * Trims leading and trailing whitespaces from strings.
     *
     * @param binder The WebDataBinder used for binding form data.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        binder.registerCustomEditor(String.class, stringTrimmerEditor);
    }

    /**
     * Handle GET requests to "/roomtype/list" and return a view displaying a list of all room types.
     *
     * @param model The model to be used by the view.
     * @return The view name for listing room types.
     */
    @GetMapping("/list")
    public String allAmenity(Model model) {
        model.addAttribute("roomtypes", roomTypeService.getAllRoomTypes());
        return "roomtype/list-roomtypes";
    }

    /**
     * Handle GET requests to "/roomtype/detail" to show details of a specific room type.
     *
     * @param model      The model to be used by the view.
     * @param roomtypeId The ID of the room type to display.
     * @return The view name for room type detail.
     */
    @GetMapping("/detail")
    public String getAmenityById(Model model, @RequestParam("roomtype_id") int roomtypeId) {
        model.addAttribute("roomtype", roomTypeService.findRoomTypeById(roomtypeId));
        return "roomtype/roomtype-detail";
    }

    /**
     * Handle GET requests to "/roomtype/add" to display the form for adding a new room type.
     *
     * @param model The model to be used by the view.
     * @return The view name for the add form.
     */
    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("roomtype", new RoomType());
        return "roomtype/roomtype-form";
    }

    /**
     * Handle POST requests to "/roomtype/save" to save a new or updated room type.
     *
     * @param roomType      The room type to save.
     * @param bindingResult The result of binding form data, used for validation errors.
     * @param model         The model to be used by the view.
     * @return The redirect URL for the list of room types.
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("roomtype") RoomType roomType,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            return "roomtype/roomtype-form";
        }
        roomTypeService.saveRoomType(roomType);
        return "redirect:/roomtype/list";
    }

    /**
     * Handle GET requests to "/roomtype/update" to display the form for updating a specific room type.
     *
     * @param roomtypeId The ID of the room type to update.
     * @param model      The model to be used by the view.
     * @return The view name for updating a room type.
     */
    @GetMapping("/update")
    public String update(@RequestParam("roomtype_id") int roomtypeId, Model model) {
        model.addAttribute("roomtype", roomTypeService.findRoomTypeById(roomtypeId));
        return "roomtype/roomtype-form";
    }

    /**
     * Handle GET requests to "/roomtype/delete" to delete a specific room type.
     *
     * @param roomtypeId The ID of the room type to delete.
     * @return The redirect URL for the list of room types.
     */
    @GetMapping("/delete")
    public String delete(@RequestParam("roomtype_id") int roomtypeId) {
        roomTypeService.deleteRoomTypeById(roomtypeId);
        return "redirect:/roomtype/list";
    }
}

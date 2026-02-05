package com.hotelmanagement.thymeleafcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hotelmanagement.dto.HomePageDTO;
import com.hotelmanagement.service.HomeService;

/**
 * Controller for handling HTTP requests related to the home page.
 * Retrieves and displays data needed for the home page, such as occupancy rates, reservation counts, etc.
 */
@Controller
public class HomePageThymeleafController {

    @Autowired
    private HomeService homeService;

    /**
     * Handles GET requests to "/home" and returns the home page view.
     * Retrieves data for the home page from the service layer and adds it to the model.
     *
     * @param model The model to be used by the view.
     * @return The view name for the home page.
     */
    @GetMapping("/home")
    public String homePage(Model model) {
        // Retrieve home page data from the service layer
        HomePageDTO homePageData = homeService.getHomePageData();

        // Add the data to the model to be used in the view
        model.addAttribute("homePageData", homePageData);

        // Return the name of the view template to be rendered
        return "home-page";
    }
}

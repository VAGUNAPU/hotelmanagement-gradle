package com.hotelmanagement.thymeleafcontroller;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling web requests related to Payment entities.
 * Provides methods for listing, viewing, adding, updating, and deleting payments.
 */
@Controller
@RequestMapping("/payment")
public class PaymentThymeleafController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Initialize custom editors for form data binding.
     * Trims leading and trailing spaces from string inputs.
     *
     * @param binder WebDataBinder to register custom editors
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        binder.registerCustomEditor(String.class, stringTrimmerEditor);
    }

    /**
     * Handle GET requests to "/payment/list".
     * Retrieves and displays a list of all payments.
     *
     * @param model the Model to add attributes for the view
     * @return view name for the list of payments
     */
    @GetMapping("/list")
    public String allPayments(Model model) {
        model.addAttribute("payments", paymentService.getAll());
        return "payment/list-payments";
    }

    /**
     * Handle GET requests to "/payment/detail".
     * Retrieves and displays details of a specific payment by its ID.
     *
     * @param paymentId the ID of the payment to retrieve
     * @param model the Model to add attributes for the view
     * @return view name for the payment details
     */
    @GetMapping("/detail")
    public String getPaymentById(@RequestParam("payment_id") int paymentId, Model model) {
        model.addAttribute("payment", paymentService.getPaymentById(paymentId));
        return "payment/payment-detail";
    }

    /**
     * Handle GET requests to "/payment/add".
     * Displays a form for adding a new payment.
     *
     * @param model the Model to add attributes for the view
     * @return view name for the payment form
     */
    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("payment", new Payment());
        return "payment/payment-form";
    }

    /**
     * Handle POST requests to "/payment/save".
     * Saves a new or updated payment.
     *
     * @param payment the Payment object to save
     * @param bindingResult the result of validation
     * @return redirect to the payment list if successful, or return to form with errors
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("payment") Payment payment, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "payment/payment-form";
        }
        paymentService.savePayment(payment);
        return "redirect:/payment/list";
    }

    /**
     * Handle GET requests to "/payment/update".
     * Displays a form for updating a specific payment by its ID.
     *
     * @param paymentId the ID of the payment to update
     * @param model the Model to add attributes for the view
     * @return view name for the payment form
     */
    @GetMapping("/update")
    public String update(@RequestParam("payment_id") int paymentId, Model model) {
        model.addAttribute("payment", paymentService.getPaymentById(paymentId));
        return "payment/payment-form";
    }

    /**
     * Handle GET requests to "/payment/delete".
     * Deletes a specific payment by its ID.
     *
     * @param paymentId the ID of the payment to delete
     * @return redirect to the payment list
     */
    @GetMapping("/delete")
    public String delete(@RequestParam("payment_id") int paymentId) {
        paymentService.deleteById(paymentId);
        return "redirect:/payment/list";
    }
}

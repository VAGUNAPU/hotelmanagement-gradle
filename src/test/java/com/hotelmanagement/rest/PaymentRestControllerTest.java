package com.hotelmanagement.rest;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.service.PaymentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Payment REST controller.
 * This class tests all the endpoints for managing payments through the REST API.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class PaymentRestControllerTest {

    @Autowired
    private MockMvc mockMvc; // Provides support for HTTP requests in tests

    @MockBean
    private PaymentService paymentService; // Mocked service to test controller behavior

    private Payment testPayment; // Sample payment object for testing

    /**
     * Setup method to initialize the test data before each test.
     */
    @BeforeEach
    void setUp() {
        testPayment = new Payment();
        testPayment.setPaymentId(1);
        testPayment.setAmount(new BigDecimal("100.00"));
        testPayment.setPaymentStatus("PAID");
    }

    /**
     * Test the endpoint to get all payments successfully.
     */
    @Test
    void getAllPayments_Success() throws Exception {
        when(paymentService.getAll()).thenReturn(Arrays.asList(testPayment));

        mockMvc.perform(get("/api/payment/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentId").value(1));

        verify(paymentService, times(1)).getAll();
    }

    /**
     * Test the endpoint to get all payments when the list is empty.
     */
    @Test
    void getAllPayments_EmptyList() throws Exception {
        when(paymentService.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/payment/all"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETALLFAILS"));

        verify(paymentService, times(1)).getAll();
    }

    /**
     * Test the endpoint to get a specific payment by its ID.
     */
    @Test
    void getPaymentById_Success() throws Exception {
        when(paymentService.getPaymentById(1)).thenReturn(testPayment);

        mockMvc.perform(get("/api/payment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(1));

        verify(paymentService, times(1)).getPaymentById(1);
    }

    /**
     * Test the endpoint to get a specific payment by its ID when the payment is not found.
     */
    @Test
    void getPaymentById_NotFound() throws Exception {
        when(paymentService.getPaymentById(1)).thenReturn(null);

        mockMvc.perform(get("/api/payment/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETFAILS"));

        verify(paymentService, times(1)).getPaymentById(1);
    }

    /**
     * Test the endpoint to get payments by their status.
     */
    @Test
    void getPaymentsByStatus_Success() throws Exception {
        when(paymentService.getPaymentByStatus("PAID")).thenReturn(Arrays.asList(testPayment));

        mockMvc.perform(get("/api/payment/status/PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentStatus").value("PAID"));

        verify(paymentService, times(1)).getPaymentByStatus("PAID");
    }

    /**
     * Test the endpoint to get payments by status when the list is empty.
     */
    @Test
    void getPaymentsByStatus_EmptyList() throws Exception {
        when(paymentService.getPaymentByStatus("PENDING")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/payment/status/PENDING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GETALLFAILS"));

        verify(paymentService, times(1)).getPaymentByStatus("PENDING");
    }

    /**
     * Test the endpoint to get the total revenue from payments.
     */
    @Test
    void getTotalRevenue_Success() throws Exception {
        when(paymentService.totalRevenue(any(Payment.class))).thenReturn(new BigDecimal("1000.00"));

        mockMvc.perform(get("/api/payment/total-revenue"))
                .andExpect(status().isOk())
                .andExpect(content().string("1000.00"));

        verify(paymentService, times(1)).totalRevenue(any(Payment.class));
    }

    /**
     * Test the endpoint to create a new payment.
     */
    @Test
    void postPayment_Success() throws Exception {
        when(paymentService.existsPayment(any(Payment.class))).thenReturn(false);

        mockMvc.perform(post("/api/payment/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.00,\"paymentStatus\":\"PAID\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("POSTSUCCESS"));

        verify(paymentService, times(1)).existsPayment(any(Payment.class));
        verify(paymentService, times(1)).savePayment(any(Payment.class));
    }

    /**
     * Test the endpoint to create a new payment when the payment already exists.
     */
    @Test
    void postPayment_AlreadyExists() throws Exception {
        when(paymentService.existsPayment(any(Payment.class))).thenReturn(true);

        mockMvc.perform(post("/api/payment/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.00,\"paymentStatus\":\"PAID\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ADDFAILS"));

        verify(paymentService, times(1)).existsPayment(any(Payment.class));
        verify(paymentService, never()).savePayment(any(Payment.class));
    }

    /**
     * Test the endpoint to delete a payment by its ID.
     */
    @Test
    void deletePayment_Success() throws Exception {
        when(paymentService.getPaymentById(1)).thenReturn(testPayment);

        mockMvc.perform(delete("/api/payment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("DELETESUCCESS"));

        verify(paymentService, times(1)).getPaymentById(1);
        verify(paymentService, times(1)).deleteById(1);
    }

    /**
     * Test the endpoint to delete a payment by its ID when the payment is not found.
     */
    @Test
    void deletePayment_NotFound() throws Exception {
        when(paymentService.getPaymentById(1)).thenReturn(null);

        mockMvc.perform(delete("/api/payment/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DLTFAILS"));

        verify(paymentService, times(1)).getPaymentById(1);
        verify(paymentService, never()).deleteById(anyInt());
    }
}

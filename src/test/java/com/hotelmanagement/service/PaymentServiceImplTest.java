package com.hotelmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.hotelmanagement.entity.Payment;
import com.hotelmanagement.repository.PaymentRepository;
import com.hotelmanagement.serviceimpl.PaymentServiceImpl;

public class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment payment1;
    private Payment payment2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Initialize Payment entities
        payment1 = new Payment();
        payment1.setAmount(new BigDecimal("100.00"));
        payment1.setPaymentStatus("Completed");

        payment2 = new Payment();
        payment2.setAmount(new BigDecimal("200.00"));
        payment2.setPaymentStatus("Pending");
    }

    @Test
    void testSavePayment() {
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment1);

        paymentService.savePayment(payment1);

        verify(paymentRepository, times(1)).save(payment1);
    }

//    @Test
//    void testSavePayment() {
//        // Arrange: Mock save method (no actual database save should occur)
//        Mockito.doNothing().when(paymentRepository).save(Mockito.any(Payment.class));  // Correct mock
//
//        // Act: Call savePayment on the service
//        paymentService.savePayment(payment1);
//
//        // Assert: Verify that save was called exactly once with the correct payment
//        Mockito.verify(paymentRepository, Mockito.times(1)).save(Mockito.any(Payment.class));  // Use Mockito.any for any Payment
//    }

    @Test
    void testGetAllPayments() {
        // Arrange: Mock findAll method to return a list of payments
        when(paymentRepository.findAll()).thenReturn(Arrays.asList(payment1, payment2));

        // Act: Call getAll on the service
        List<Payment> payments = paymentService.getAll();

        // Assert: Verify the result and that the repository method was called
        assertNotNull(payments);
        assertEquals(2, payments.size());
        verify(paymentRepository, times(1)).findAll();
    }

    @Test
    void testGetPaymentById() {
        // Arrange: Mock findById method to return a payment
        when(paymentRepository.findById(1)).thenReturn(Optional.of(payment1));

        // Act: Call getPaymentById on the service
        Payment foundPayment = paymentService.getPaymentById(1);

        // Assert: Verify the result and that the repository method was called
        assertNotNull(foundPayment);
        assertEquals(payment1, foundPayment);
        verify(paymentRepository, times(1)).findById(1);
    }

    @Test
    void testGetPaymentById_NotFound() {
        // Arrange: Mock findById method to return an empty Optional
        when(paymentRepository.findById(1)).thenReturn(Optional.empty());

        // Act: Call getPaymentById on the service
        Payment foundPayment = paymentService.getPaymentById(1);

        // Assert: Verify the result and that the repository method was called
        assertNull(foundPayment);
        verify(paymentRepository, times(1)).findById(1);
    }

    @Test
    void testGetPaymentByStatus() {
        // Arrange: Mock findByPaymentStatus method to return a list of payments
        when(paymentRepository.findByPaymentStatus("Completed")).thenReturn(Arrays.asList(payment1));

        // Act: Call getPaymentByStatus on the service
        List<Payment> completedPayments = paymentService.getPaymentByStatus("Completed");

        // Assert: Verify the result and that the repository method was called
        assertNotNull(completedPayments);
        assertEquals(1, completedPayments.size());
        assertEquals(payment1, completedPayments.get(0));
        verify(paymentRepository, times(1)).findByPaymentStatus("Completed");
    }

    @Test
    void testTotalRevenue() {
        // Arrange: Mock getAll to return payments
        when(paymentRepository.findAll()).thenReturn(Arrays.asList(payment1, payment2));

        // Act: Call totalRevenue on the service
        BigDecimal totalRevenue = paymentService.totalRevenue(payment1);

        // Assert: Verify the result
        assertNotNull(totalRevenue);
        assertEquals(new BigDecimal("300.00"), totalRevenue);
        verify(paymentRepository, times(1)).findAll();
    }

    @Test
    void testDeleteById() {
        // Arrange: Mock deleteById method
        doNothing().when(paymentRepository).deleteById(1);

        // Act: Call deleteById on the service
        paymentService.deleteById(1);

        // Assert: Verify that deleteById was called once
        verify(paymentRepository, times(1)).deleteById(1);
    }

    @Test
    void testExistsPayment() {
        // Arrange: Mock existsByAmountAndPaymentDateAndReservation to return true
        when(paymentRepository.existsByAmountAndPaymentDateAndReservation(any(BigDecimal.class), any(), any()))
                .thenReturn(true);

        // Act: Call existsPayment on the service
        boolean exists = paymentService.existsPayment(payment1);

        // Assert: Verify the result
        assertTrue(exists);
        verify(paymentRepository, times(1))
                .existsByAmountAndPaymentDateAndReservation(payment1.getAmount(), payment1.getPaymentDate(), payment1.getReservation());
    }

    @Test
    void testExistsPayment_NotFound() {
        // Arrange: Mock existsByAmountAndPaymentDateAndReservation to return false
        when(paymentRepository.existsByAmountAndPaymentDateAndReservation(any(BigDecimal.class), any(), any()))
                .thenReturn(false);

        // Act: Call existsPayment on the service
        boolean exists = paymentService.existsPayment(payment1);

        // Assert: Verify the result
        assertFalse(exists);
        verify(paymentRepository, times(1))
                .existsByAmountAndPaymentDateAndReservation(payment1.getAmount(), payment1.getPaymentDate(), payment1.getReservation());
    }
}


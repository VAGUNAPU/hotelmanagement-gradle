package com.hotelmanagement.service;

import com.hotelmanagement.entity.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    void savePayment(Payment payment) ;
    List<Payment> getAll() ;
    Payment getPaymentById(int id) ;
    List<Payment> getPaymentByStatus(String status) ;
    BigDecimal totalRevenue(Payment payment) ;
    void deleteById(int id) ;
    boolean existsPayment(Payment payment);
}

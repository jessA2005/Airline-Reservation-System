package com.airline.payment.repository;
import com.airline.payment.Payment;
import java.util.List;


public interface PaymentRepository {
    public void save(Payment payment);
    public Payment findById(String paymentId);
    public List<Payment> findAll();

}

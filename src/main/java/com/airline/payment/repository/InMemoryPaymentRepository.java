package com.airline.payment.repository;
import com.airline.payment.Payment;

import java.util.ArrayList;

import java.util.List;


public class InMemoryPaymentRepository implements PaymentRepository{
    private final List<Payment> payments = new ArrayList<>();
    public void save(Payment payment){
        payments.add(payment);

    }
    public Payment findById(String paymentId){
        if (paymentId==null){
            return null;
        }
        
        for (Payment payment : payments) {
            if(payment.getPaymentId().equals(paymentId)){
                return payment;
            }
        }
        return null;

    }
    public List<Payment> findAll(){
        return List.copyOf(payments);

    }
    
}

package com.airline.payment.policy;

import com.airline.payment.Payment;

public class FullRefundPolicy implements RefundPolicy{
    public double calculateRefundAmount(Payment payment){
        if(payment==null){
            return 0.0;
        }
        else{
            return payment.getAmount();
        }
        

    }
    
}

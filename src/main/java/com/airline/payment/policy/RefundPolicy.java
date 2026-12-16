package com.airline.payment.policy;

import com.airline.payment.Payment;

public interface RefundPolicy {
    public double calculateRefundAmount(Payment payment);
}

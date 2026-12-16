package com.airline.payment;

import com.airline.payment.repository.InMemoryPaymentRepository;
import com.airline.payment.repository.PaymentRepository;
import com.airline.payment.policy.FullRefundPolicy;
import com.airline.payment.policy.RefundPolicy;

import java.util.List;

public class PaymentManager {
    private final RefundPolicy refundPolicy;
    private final PaymentRepository paymentRepository;

    public PaymentManager(){
        this(new InMemoryPaymentRepository(), new FullRefundPolicy());
    }
    //Dependency injection 
    public PaymentManager(PaymentRepository repository){
        this(repository,new FullRefundPolicy());

    }
    public PaymentManager(PaymentRepository repository, RefundPolicy refundPolicy)throws IllegalArgumentException{
        if(refundPolicy==null || repository==null) throw new IllegalArgumentException("Repository and refund policy cannot be null.");
        this.paymentRepository=repository;
        this.refundPolicy=refundPolicy;
        
    }

    public boolean processPayment(Payment payment, PaymentMethod method)throws IllegalArgumentException{
        if(payment==null||method==null) throw new IllegalArgumentException("Payment transaction and payment method cannot be null.");
        else if (findPayment(payment.getPaymentId())!=null) throw new IllegalArgumentException("Duplicate transaction: Payment with ID " + payment.getPaymentId() + " already exists.");
        boolean isSuccess=payment.processPayment(method);
        paymentRepository.save(payment);
        return isSuccess;
    }
    public Payment findPayment(String paymentId){
        return paymentRepository.findById(paymentId);     
    }
    public void cancelPayment(String paymentId)throws IllegalArgumentException{
        Payment payment=findPayment(paymentId);
        if(payment==null) throw new IllegalArgumentException("Payment with ID "+paymentId+" is not found");
        else { 
            payment.cancelPayment();
        }
    }
    public boolean processRefund(String paymentId){
        Payment payment=findPayment(paymentId);
        if(payment==null){
            return false;
        }
        else {
            if(payment.getPaymentStatus()!=PaymentStatus.SUCCESSFUL){
                return false;
            }
            PaymentMethod method =payment.getPaymentMethod();
            if(!(method instanceof Refundable)){
                return false;
            }
            else {
                Refundable refundableMethod=(Refundable) method;
                try{
                    boolean isRefundable=refundableMethod.refund(payment.getAmount());
                    if(isRefundable){
                        payment.setStatus(PaymentStatus.REFUNDED);
                        return true;
                    }
                }catch(IllegalArgumentException e){
                    return false;
                }

            }
        }
        return false;

    }

    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }


    public void displayPayments(){
        List<Payment> allPayments=paymentRepository.findAll();
        if(allPayments.isEmpty()){
            System.out.println("[Payment Manager] No payment records found");

        }
        else{
            for(Payment p: allPayments){
                System.out.println(p.displayInfo());
                System.out.println("--------------------");
            }
        }
    }

}

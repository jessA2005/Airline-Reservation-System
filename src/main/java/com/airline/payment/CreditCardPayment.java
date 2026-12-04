package com.airline.payment;

public class CreditCardPayment implements Refundable,PaymentMethod {
    private String cardNumber;
    private String cardHolderName;

    public CreditCardPayment(String cardNumber , String cardHolderName){
        this.cardHolderName=cardHolderName;
        this.cardNumber=cardNumber;

    }
    public String getCardHolderName() {
        return cardHolderName;
    }
    
    /** Return only a masked value; payment credentials must never be displayed or logged. */
    public String getMaskedCardNumber(){
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override 
    public boolean pay(double amount)throws IllegalArgumentException{
        if(amount<=0)  throw new IllegalArgumentException("Payment amount must be greater than zero");
        else if(cardHolderName==null||cardHolderName.trim().isEmpty())   throw new IllegalArgumentException("Cardholder name cannot be null or empty.");
        else if(cardNumber==null) throw new IllegalArgumentException("Card number cannot be null or empty");
        else if(cardNumber.trim().length()<16)    throw new IllegalArgumentException("Card number must contain at least 16 digits.");
        else  {
            // This is a demo authorization. Replace with a payment provider before real use.
            return true;
        }
    }

    @Override 
    public boolean refund(double amount) throws IllegalArgumentException {
       if(amount<=0)  throw new IllegalArgumentException("Refund amount must be greater than zero");
        else if(cardHolderName==null||cardHolderName.trim().isEmpty())   throw new IllegalArgumentException("Cardholder name cannot be null or empty.");
        else if(cardNumber==null) throw new IllegalArgumentException("Card number cannot be null or empty");
        else if(cardNumber.trim().length()<16)    throw new IllegalArgumentException("Card number must contain at least 16 digits.");
        else  {
            // This is a demo refund. Replace with a payment provider before real use.
            return true;
        }

    }
    
}

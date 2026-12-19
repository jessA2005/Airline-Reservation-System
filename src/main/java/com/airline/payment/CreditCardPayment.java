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
        if (cardNumber == null) return "****";
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (digits.length() < 4) return "****";
        return "**** **** **** " + digits.substring(digits.length() - 4);
    }

    private void validateCardDetails() {
        if (cardHolderName == null || cardHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Cardholder name cannot be null or empty.");
        }
        if (!cardHolderName.trim().matches("[\\p{L}][\\p{L}\\p{M} .'-]*")) {
            throw new IllegalArgumentException("Cardholder name must contain letters.");
        }
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Card number cannot be null or empty.");
        }
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("[0-9]{16,19}")) {
            throw new IllegalArgumentException("Card number must contain 16 to 19 digits.");
        }
    }

    @Override 
    public boolean pay(double amount)throws IllegalArgumentException{
        if(amount<=0)  throw new IllegalArgumentException("Payment amount must be greater than zero");
        validateCardDetails();
        // This is a demo authorization. Replace with a payment provider before real use.
        return true;
    }

    @Override 
    public boolean refund(double amount) throws IllegalArgumentException {
       if(amount<=0)  throw new IllegalArgumentException("Refund amount must be greater than zero");
        validateCardDetails();
        // This is a demo refund. Replace with a payment provider before real use.
        return true;
    }
    
}

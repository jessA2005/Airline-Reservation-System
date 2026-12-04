package com.airline.flight;

public class DomesticFlight extends Flight {
    private double domesticTax;

    public DomesticFlight(String flightId, double basePrice, Airport origin, Airport destination, double domesticTax) {
        super(flightId, basePrice, origin, destination);
        
        if (domesticTax < 0) {
            throw new IllegalArgumentException("Domestic tax cannot be negative.");
        }
        this.domesticTax = domesticTax;
    }

    public double getDomesticTax() {
        return domesticTax;
    }

    @Override
    public double calculatePrice() {
        return basePrice + domesticTax;
    }

    @Override
    public String displayInfo() {
        return 
            "=== Domestic Flight ===" +
            "Flight ID: " + flightId +
            "Route: " + origin + " -> " + destination +
            "Base Price: " + basePrice + " | Domestic Tax: " + domesticTax +
            "Total Price: " + calculatePrice();
    }
}

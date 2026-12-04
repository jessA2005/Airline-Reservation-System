package com.airline.flight;

import java.time.LocalDateTime;

public class InternationalFlight extends Flight {
    private double internationalTax;
    private String visaRequirements;

    public InternationalFlight(String flightId, double basePrice, Airport origin, Airport destination, double internationalTax, String visaRequirements) {
        super(flightId, basePrice, origin, destination);

        if (internationalTax < 0) {
            throw new IllegalArgumentException("International tax cannot be negative.");
        }
        this.internationalTax = internationalTax;
    
        if (visaRequirements == null || visaRequirements.trim().isEmpty()) {
            throw new IllegalArgumentException("Visa requirements cannot be null or empty.");
        }
        this.visaRequirements = visaRequirements;
    }

    public InternationalFlight(String flightId, double basePrice, Airport origin, Airport destination,
                               double internationalTax, String visaRequirements,
                               LocalDateTime departureTime, LocalDateTime arrivalTime) {
        this(flightId, basePrice, origin, destination, internationalTax, visaRequirements);
        setSchedule(departureTime, arrivalTime);
    }
    @Override
    public double calculatePrice() {
        return basePrice + internationalTax;
    }

    public double getInternationalTax() {
        return internationalTax;
    }

    public String getVisaRequirements() {
        return visaRequirements;
    }

    @Override
    public String displayInfo() {

        return 
            "=== International Flight ===" +
            "Flight ID: " + flightId +
            "Route: " + origin + " -> " + destination +
            "Base Price: " + basePrice + " | International Tax: " + internationalTax +
            "Visa Requirements: " + visaRequirements +
            "Total Price: " + calculatePrice();
    }
}

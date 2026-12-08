package com.airline.booking;

public enum SeatClass {
    ECONOMY(1.0),
    BUSINESS(1.75),
    FIRST_CLASS(2.5);

    // multiplied with flight.calculatePrice() to get the booking total
    private final double priceMultiplier;

    SeatClass(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}

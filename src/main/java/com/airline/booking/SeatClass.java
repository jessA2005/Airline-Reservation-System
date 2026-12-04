/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;

/**
 *
 * @author yasmaan
 */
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

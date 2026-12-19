/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking.pricing;


import com.airline.booking.Seat;
import com.airline.flight.Flight;
import com.airline.user.Passenger;

/**
 *
 * @author yasmaan
 */


public interface PricingStrategy {
    double calculate(Flight flight, Seat seat, Passenger passenger);

    default double getDiscountRate(Passenger passenger) {
        return 0.0;
    }
}

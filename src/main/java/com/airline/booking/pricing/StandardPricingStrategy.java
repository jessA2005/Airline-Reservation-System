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


public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public double calculate(Flight flight, Seat seat, Passenger passenger) {
        return flight.calculatePrice() * seat.getSeatClass().getPriceMultiplier();
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking.repository;

/**
 *
 * @author yasmaan
 */
import com.airline.booking.Booking;
import com.airline.flight.Flight;
import com.airline.user.Passenger;
import java.util.List;

public interface BookingRepository {
    void save(Booking booking);
    Booking findById(String bookingId);
    List<Booking> findByPassenger(Passenger passenger);
    List<Booking> findByFlight(Flight flight);
    List<Booking> findAll();
}

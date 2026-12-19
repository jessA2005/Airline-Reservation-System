/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking.repository;


import com.airline.booking.Booking;
import com.airline.flight.Flight;
import com.airline.user.Passenger;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author yasmaan
 */

public class InMemoryBookingRepository implements BookingRepository {

    private final List<Booking> bookings = new ArrayList<>();

    @Override
    public void save(Booking booking) {
        bookings.add(booking);
    }

    @Override
    public Booking findById(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (Booking booking : bookings) {
            if (booking.getBookingId().equals(bookingId)) {
                return booking;
            }
        }
        return null;
    }

    @Override
    public List<Booking> findByPassenger(Passenger passenger) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.isOwnedBy(passenger)) {
                result.add(booking);
            }
        }
        return List.copyOf(result);
    }

    @Override
    public List<Booking> findByFlight(Flight flight) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.getFlight().getFlightId().equals(flight.getFlightId())) {
                result.add(booking);
            }
        }
        return List.copyOf(result);
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings);
    }
}

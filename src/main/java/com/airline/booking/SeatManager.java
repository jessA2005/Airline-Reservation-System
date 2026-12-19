/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.airline.flight.Flight;

/**
 *
 * @author yasmaan
 */


public class SeatManager {

    private final Map<String, List<Seat>> seats = new HashMap<>();

    /** Adds the application's standard 26-seat layout to a newly registered flight. */
    public void initializeStandardSeatInventory(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }
        if (!getSeats(flight).isEmpty()) {
            throw new IllegalArgumentException("Seats are already configured for flight " + flight.getFlightId() + ".");
        }

        for (int row = 1; row <= 12; row++) {
            addSeat(flight, new Seat(row + "A", SeatClass.ECONOMY));
            addSeat(flight, new Seat(row + "B", SeatClass.ECONOMY));
        }
        addSeat(flight, new Seat("1C", SeatClass.BUSINESS));
        addSeat(flight, new Seat("1D", SeatClass.FIRST_CLASS));
    }

    public void addSeat(Flight flight, Seat seat) {
        if (flight == null) throw new IllegalArgumentException("Flight cannot be null.");
        if (seat == null) throw new IllegalArgumentException("Seat cannot be null.");
        if (findSeat(flight, seat.getSeatNumber()) != null)
            throw new IllegalArgumentException("Seat " + seat.getSeatNumber() + " already exists on flight " + flight.getFlightId() + ".");
        if (!seats.containsKey(flight.getFlightId())) {
            seats.put(flight.getFlightId(), new ArrayList<>());
        }
        seats.get(flight.getFlightId()).add(seat);
    }

    public List<Seat> getSeats(Flight flight) {
        if (flight == null) return new ArrayList<>();
        List<Seat> flightSeats = seats.get(flight.getFlightId());
        if (flightSeats == null) return new ArrayList<>();
        return new ArrayList<>(flightSeats);
    }

    public List<Seat> getAvailableSeats(Flight flight) {
        List<Seat> available = new ArrayList<>();
        for (Seat seat : getSeats(flight)) {
            if (seat.isAvailable()) available.add(seat);
        }
        return available;
    }

    public void removeSeats(Flight flight) {
        if (flight != null) {
            seats.remove(flight.getFlightId());
        }
    }

    public Seat findSeat(Flight flight, String seatNumber) {
        if (seatNumber == null) return null;
        for (Seat seat : getSeats(flight)) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) return seat;
        }
        return null;
    }

    // true only if this exact Seat object was registered for this flight
    public boolean belongsTo(Flight flight, Seat seat) {
        return seat != null && findSeat(flight, seat.getSeatNumber()) == seat;
    }
}

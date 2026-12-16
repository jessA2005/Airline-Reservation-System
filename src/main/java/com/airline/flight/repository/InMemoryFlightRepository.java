package com.airline.flight.repository;

import com.airline.flight.Flight;
import java.util.ArrayList;
import java.util.List;

public class InMemoryFlightRepository implements FlightRepository {
    private final List<Flight> flights = new ArrayList<>();

    @Override
    public void save(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        deleteById(flight.getFlightId());
        flights.add(flight);
    }

    @Override
    public boolean deleteById(String flightId) {
        if (flightId == null) {
            return false;
        }
        return flights.removeIf(f -> f.getFlightId() != null && f.getFlightId().equalsIgnoreCase(flightId));
    }

    @Override
    public Flight findById(String flightId) {
        if (flightId == null) {
            return null;
        }
        for (Flight flight : flights) {
            if (flight.getFlightId() != null && flight.getFlightId().equalsIgnoreCase(flightId)) {
                return flight;
            }
        }
        return null;
    }

    @Override
    public List<Flight> findAll() {
        return List.copyOf(flights);
    }
}

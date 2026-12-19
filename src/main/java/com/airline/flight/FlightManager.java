package com.airline.flight;

import com.airline.flight.filter.FlightFilter;
import com.airline.flight.filter.RouteFlightFilter;
import com.airline.flight.repository.FlightRepository;
import com.airline.flight.repository.InMemoryFlightRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDateTime;

public class FlightManager {
    private final FlightRepository repository;

    public FlightManager() {
        this(new InMemoryFlightRepository());
    }

    public FlightManager(FlightRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("FlightRepository cannot be null.");
        }
        this.repository = repository;
    }

    public void addFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }
        if (flight.getDepartureTime() != null
                && !flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Flight departure time must be in the future.");
        }
        if (findFlight(flight.getFlightId()) != null) {
            throw new IllegalArgumentException("Flight with ID " + flight.getFlightId() + " already exists.");
        }
        repository.save(flight);
    }

    public boolean removeFlight(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            return false;
        }
        return repository.deleteById(flightId);
    }

    public Flight findFlight(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            return null;
        }
        return repository.findById(flightId);
    }

    public List<Flight> searchFlights(FlightFilter filter) {
        if (filter == null) {
            return List.of();
        }
        List<Flight> result = new ArrayList<>();
        for (Flight flight : repository.findAll()) {
            if (filter.matches(flight)) {
                result.add(flight);
            }
        }
        return List.copyOf(result);
    }

    public List<Flight> searchFlights(String from, String to) {
        return searchFlights(new RouteFlightFilter(from, to));
    }

    /** A defensive snapshot for UI tables; the manager retains ownership of its collection. */
    public List<Flight> getAllFlights() {
        return repository.findAll();
    }

    /** Legacy console presentation; remove after all callers consume getAllFlights(). */
    @Deprecated
    public void displayFlights() {
        List<Flight> allFlights = repository.findAll();
        if (allFlights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        System.out.println("=== Flights List ===");
        for (Flight flight : allFlights) {
            flight.displayInfo();
            System.out.println();
        }
    }

    public <T extends Comparable<T>> void sortFlights(List<T> flights) {
        if (flights == null) {
            throw new IllegalArgumentException("Flights list cannot be null.");
        }
        Collections.sort(flights);
    }
}

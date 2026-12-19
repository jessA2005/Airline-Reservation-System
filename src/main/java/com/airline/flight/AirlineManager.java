package com.airline.flight;

import com.airline.flight.repository.AirlineRepository;
import com.airline.flight.repository.InMemoryAirlineRepository;

import java.util.List;

public class AirlineManager {
    private final AirlineRepository repository;

    public AirlineManager() {
        this(new InMemoryAirlineRepository());
    }

    public AirlineManager(AirlineRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("AirlineRepository cannot be null.");
        }
        this.repository = repository;
    }

    public void addAirline(Airline airline) {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null.");
        }
        if (findAirline(airline.getAirlineId()) != null) {
            throw new IllegalArgumentException("Airline with ID " + airline.getAirlineId() + " already exists.");
        }
        repository.save(airline);
    }

    public boolean removeAirline(String airlineId) {
        if (airlineId == null || airlineId.trim().isEmpty()) {
            return false;
        }
        return repository.deleteById(airlineId);
    }

    public Airline findAirline(String airlineId) {
        if (airlineId == null || airlineId.trim().isEmpty()) {
            return null;
        }
        return repository.findById(airlineId);
    }

    /** Defensive snapshot for UI tables and reports. */
    public List<Airline> getAllAirlines() {
        return repository.findAll();
    }

    /** Legacy console presentation; remove after callers use getAllAirlines(). */
    @Deprecated
    public void displayAirlines() {
        List<Airline> allAirlines = repository.findAll();
        if (allAirlines.isEmpty()) {
            System.out.println("No airlines available.");
            return;
        }
        System.out.println("=== Airlines List ===");
        for (Airline airline : allAirlines) {
            airline.displayInfo();
        }
    }
}
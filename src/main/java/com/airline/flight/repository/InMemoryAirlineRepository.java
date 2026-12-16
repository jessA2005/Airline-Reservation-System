package com.airline.flight.repository;

import com.airline.flight.Airline;
import java.util.ArrayList;
import java.util.List;

public class InMemoryAirlineRepository implements AirlineRepository {
    private final List<Airline> airlines = new ArrayList<>();

    @Override
    public void save(Airline airline) {
        if (airline == null) {
            throw new IllegalArgumentException("Airline cannot be null");
        }
        deleteById(airline.getAirlineId());
        airlines.add(airline);
    }

    @Override
    public boolean deleteById(String airlineId) {
        if (airlineId == null) {
            return false;
        }
        return airlines.removeIf(a -> a.getAirlineId() != null && a.getAirlineId().equalsIgnoreCase(airlineId));
    }

    @Override
    public Airline findById(String airlineId) {
        if (airlineId == null) {
            return null;
        }
        for (Airline airline : airlines) {
            if (airline.getAirlineId() != null && airline.getAirlineId().equalsIgnoreCase(airlineId)) {
                return airline;
            }
        }
        return null;
    }

    @Override
    public List<Airline> findAll() {
        return List.copyOf(airlines);
    }
}
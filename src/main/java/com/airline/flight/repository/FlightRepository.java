package com.airline.flight.repository;

import com.airline.flight.Flight;
import java.util.List;

public interface FlightRepository {
    void save(Flight flight);
    boolean deleteById(String flightId);
    Flight findById(String flightId);
    List<Flight> findAll();
}

package com.airline.flight.repository;

import com.airline.flight.Airline;

import java.util.List;

public interface AirlineRepository {
    void save(Airline airline);
    boolean deleteById(String airlineId);
    Airline findById(String airlineId);
    List<Airline> findAll();
}

package com.airline.flight.filter;

import com.airline.flight.Flight;

@FunctionalInterface
public interface FlightFilter {
    boolean matches(Flight flight);
}

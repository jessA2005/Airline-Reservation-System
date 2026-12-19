package com.airline.flight.filter;

import com.airline.flight.Airport;
import com.airline.flight.Flight;

public class RouteFlightFilter implements FlightFilter {
    private final String from;
    private final String to;

    public RouteFlightFilter(String from, String to) {
        this.from = (from == null) ? null : from.trim();
        this.to = (to == null) ? null : to.trim();
    }

    @Override
    public boolean matches(Flight flight) {
        if (flight == null || from == null || from.isBlank() || to == null || to.isBlank()) {
            return false;
        }
        Airport origin = flight.getOrigin();
        Airport destination = flight.getDestination();
        if (origin == null || destination == null) {
            return false;
        }
        boolean originMatches = from.equalsIgnoreCase(origin.getAirportCode())
                || from.equalsIgnoreCase(origin.getCity());
        boolean destinationMatches = to.equalsIgnoreCase(destination.getAirportCode())
                || to.equalsIgnoreCase(destination.getCity());
        return originMatches && destinationMatches;
    }
}
package com.airline.flight.filter;

import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.flight.LocationNormalizer;

public class RouteFlightFilter implements FlightFilter {
    private final String from;
    private final String to;

    public RouteFlightFilter(String from, String to) {
        this.from = LocationNormalizer.normalizeSearchText(from);
        this.to = LocationNormalizer.normalizeSearchText(to);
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
        boolean originMatches = from.equals(LocationNormalizer.normalizeSearchText(origin.getAirportCode()))
                || from.equals(LocationNormalizer.normalizeSearchText(origin.getCity()));
        boolean destinationMatches = to.equals(LocationNormalizer.normalizeSearchText(destination.getAirportCode()))
                || to.equals(LocationNormalizer.normalizeSearchText(destination.getCity()));
        return originMatches && destinationMatches;
    }
}

package com.airline.ui.controller;

import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.flight.FlightStatus;
import com.airline.system.AirlineSystem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SearchFlightsController {

    private final AirlineSystem system;
    private final Consumer<Flight> onSelectSeat;

    public SearchFlightsController(AirlineSystem system, Consumer<Flight> onSelectSeat) {
        if (system == null) {
            throw new IllegalArgumentException("AirlineSystem is required.");
        }
        this.system = system;
        this.onSelectSeat = onSelectSeat;
    }

    public List<Airport> getAvailableAirports() {
        List<Airport> airports = new ArrayList<>();
        for (Flight flight : system.getFlightManager().getAllFlights()) {
            if (flight.getStatus() == FlightStatus.CANCELLED) {
                continue;
            }
            addAirportIfMissing(airports, flight.getOrigin());
            addAirportIfMissing(airports, flight.getDestination());
        }
        return airports;
    }

    public List<Flight> getAllFlights() {
        return system.getFlightManager().getAllFlights().stream()
                .filter(this::hasNotDeparted)
                .toList();
    }

    public List<Flight> filterFlights(Airport from, Airport to, LocalDate date) {
        return system.getFlightManager().getAllFlights().stream()
                .filter(this::hasNotDeparted)
                .filter(flight -> from == null || flight.getOrigin().getAirportCode()
                        .equalsIgnoreCase(from.getAirportCode()))
                .filter(flight -> to == null || flight.getDestination().getAirportCode()
                        .equalsIgnoreCase(to.getAirportCode()))
                .filter(flight -> date == null || (flight.getDepartureTime() != null
                        && flight.getDepartureTime().toLocalDate().equals(date)))
                .toList();
    }

    public List<Flight> sortFlightsByPrice(List<Flight> flights) {
        if (flights == null) {
            throw new IllegalArgumentException("Flights cannot be null.");
        }
        List<Flight> sortedFlights = new ArrayList<>(flights);
        system.getFlightManager().sortFlights(sortedFlights);
        return List.copyOf(sortedFlights);
    }

    private boolean hasNotDeparted(Flight flight) {
        return flight.getStatus() != FlightStatus.CANCELLED
                && (flight.getDepartureTime() == null
                || flight.getDepartureTime().isAfter(LocalDateTime.now()));
    }

    public int getAvailableSeatCount(Flight flight) {
        return system.getSeatManager().getAvailableSeats(flight).size();
    }

    public void onSelectSeatClicked(Flight flight) {
        if (onSelectSeat != null) {
            onSelectSeat.accept(flight);
        }
    }

    private void addAirportIfMissing(List<Airport> airports, Airport candidate) {
        boolean exists = airports.stream().anyMatch(airport ->
                airport.getAirportCode().equalsIgnoreCase(candidate.getAirportCode()));
        if (!exists) {
            airports.add(candidate);
        }
    }
}

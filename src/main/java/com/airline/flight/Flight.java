package com.airline.flight;

import java.time.LocalDateTime;

public abstract class Flight implements Comparable<Flight> {
    protected String flightId;
    protected double basePrice;
    protected Airport origin;
    protected Airport destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private FlightStatus status = FlightStatus.SCHEDULED;

    public Flight(String flightId, double basePrice, Airport origin, Airport destination) {
        setFlightId(flightId);
        setBasePrice(basePrice);
        setOrigin(origin);
        setDestination(destination);
    }

    /** Schedule-aware constructor; prefer this for new flights shown in the booking flow. */
    public Flight(String flightId, double basePrice, Airport origin, Airport destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime) {
        this(flightId, basePrice, origin, destination);
        setSchedule(departureTime, arrivalTime);
    }

    public void setSchedule(LocalDateTime departureTime, LocalDateTime arrivalTime) {
        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException("Departure and arrival times are required.");
        }
        if (!arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException("Arrival time must be after departure time.");
        }
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    /** Null for legacy flights created without schedule data. */
    public LocalDateTime getDepartureTime() { return departureTime; }
    /** Null for legacy flights created without schedule data. */
    public LocalDateTime getArrivalTime() { return arrivalTime; }

    public FlightStatus getStatus() {
        return status;
    }

    public void cancel() {
        status = FlightStatus.CANCELLED;
    }

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            throw new IllegalArgumentException("Flight ID cannot be null or empty.");
        }
        this.flightId = flightId;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.basePrice = basePrice;
    }

    public Airport getOrigin() {
        return origin;
    }

    public void setOrigin(Airport origin) {
        if (origin == null) {
            throw new IllegalArgumentException("Origin airport cannot be null.");
        }
        if (this.destination != null && origin.getAirportCode().equalsIgnoreCase(this.destination.getAirportCode())) {
            throw new IllegalArgumentException("Origin and destination airports cannot be the same.");
        }
        this.origin = origin;
    }

    public Airport getDestination() {
        return destination;
    }

    public void setDestination(Airport destination) {
        if (destination == null) {
            throw new IllegalArgumentException("Destination airport cannot be null.");
        }
        if (this.origin != null && destination.getAirportCode().equalsIgnoreCase(this.origin.getAirportCode())) {
            throw new IllegalArgumentException("Origin and destination airports cannot be the same.");
        }
        this.destination = destination;
    }

    public abstract double calculatePrice();

    public abstract String displayInfo();

    @Override
    public int compareTo(Flight other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare to a null flight.");
        }
        return Double.compare(this.calculatePrice(), other.calculatePrice());
    }
}

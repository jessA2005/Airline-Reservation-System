package com.airline.booking;

import com.airline.user.Passenger;
import com.airline.flight.Flight;
import java.util.UUID;

public class Booking {
    private final String bookingId;
    private BookingStatus status;
    private double totalAmount;
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    
public Booking(String bookingId, Passenger passenger, Flight flight, Seat seat) {
    this.bookingId = UUID.randomUUID().toString();
    this.passenger = passenger;
    this.flight = flight;
    this.seat = seat;
    this.status = BookingStatus.PENDING;
}
    public void confirmBooking() {
    if (status == BookingStatus.PENDING && !seat.isAvailable())
            status = BookingStatus.CONFIRMED;
   
    }
    public void cancelBooking() {
    if(status!=BookingStatus.CANCELLED) {
    status = BookingStatus.CANCELLED;
    seat.release();
    }
    }

    public double calculateTotal() {
        totalAmount = flight.calculatePrice();
        return totalAmount;
    }
    public String getBookingId() {
        return bookingId;
    }
    public Passenger getPassenger() {
        return passenger;
    }
    public Flight getFlight() {
        return flight;
    }
    public Seat getSeat() {
        return seat;
    }
    public BookingStatus getStatus() {
        return status;
    }
    public double getTotalAmount() {
        return totalAmount;
    }

    public String displayInfo() {
        return "Booking ID: " + bookingId +
                "Passenger: " + passenger.getPassportNumber() +
                "Flight: " + flight.getFlightId() +
                "Seat: " + seat.getSeatNumber() +
                "Status: " + status +
                "Total: " + totalAmount;
    }

}

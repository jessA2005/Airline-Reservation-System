/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;
import com.airline.user.Passenger;
import com.airline.flight.Flight;
import com.airline.booking.pricing.PricingStrategy;
import com.airline.booking.pricing.FrequentFlyerPricingStrategy;
import com.airline.booking.exception.InvalidBookingException;
import java.util.UUID;

/**
 *
 * @author yasmaan
 */

/****
 * METHODS
 * confirmBooking(), cancelBooking(), calculateTotal(), 
 * getBookingId(), getPassenger(),getFlight(), getSeat(), getStatus()
 * getTotalAmount(), displayInfo()
 * 
*/

public class Booking {
    private final String bookingId;
    private BookingStatus status;
    private double totalAmount;
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    private final PricingStrategy pricingStrategy;
    private String paymentId; // set once the booking is paid for (null until then)

    public Booking(Passenger passenger, Flight flight, Seat seat) {
        this(passenger, flight, seat, new FrequentFlyerPricingStrategy());
    }

    public Booking(Passenger passenger, Flight flight, Seat seat, PricingStrategy pricingStrategy) {
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
        if (flight == null) throw new IllegalArgumentException("Flight cannot be null.");
        if (seat == null) throw new IllegalArgumentException("Seat cannot be null.");
        if (pricingStrategy == null) throw new IllegalArgumentException("PricingStrategy cannot be null.");
        this.bookingId = UUID.randomUUID().toString();
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.pricingStrategy = pricingStrategy;
        this.status = BookingStatus.PENDING;
        calculateTotal();
    }

    public void confirmBooking() throws InvalidBookingException {
        if (status != BookingStatus.PENDING)
            throw new InvalidBookingException("Only pending bookings can be confirmed (current status: " + status + ").");
        if (seat.isAvailable())
            throw new InvalidBookingException("Seat " + seat.getSeatNumber() + " is not reserved for this booking.");
        status = BookingStatus.CONFIRMED;
    }

    public void cancelBooking() throws InvalidBookingException {
        if (status == BookingStatus.CANCELLED)
            throw new InvalidBookingException("Booking is already cancelled.");
        status = BookingStatus.CANCELLED;
        seat.release();
    }

    public double calculateTotal() {
        totalAmount = pricingStrategy.calculate(flight, seat, passenger);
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

    public String getPaymentId() {
        return paymentId;
    }

    // getters for javafx Ttableview columns (prop val factory)
    public String getFlightId() {
        return flight.getFlightId();
    }

    public String getSeatNumber() {
        return seat.getSeatNumber();
    }

    public SeatClass getSeatClass() {
        return seat.getSeatClass();
    }

    public String getPassportNumber() {
        return passenger.getPassportNumber();
    }

    public void attachPayment(String paymentId) {
        if (paymentId == null || paymentId.isBlank())
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        this.paymentId = paymentId;
    }

    public boolean isOwnedBy(Passenger other) {
        return other != null && passenger.getPassportNumber().equals(other.getPassportNumber());
    }

    /** remove after render booking fields UI. */
    @Deprecated
    public void displayInfo() {
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Passenger: " + passenger.getPassportNumber());
        System.out.println("Flight: " + flight.getFlightId());
        System.out.println("Seat: " + seat.getSeatNumber() + " (" + seat.getSeatClass() + ")");
        System.out.println("Status: " + status);
        System.out.println("Total: " + totalAmount);
    }

    @Override
    public String toString() {
        return flight.getFlightId() + " | Seat " + seat.getSeatNumber() + " (" + seat.getSeatClass() + ") | "
                + status + " | " + String.format("%.2f", totalAmount);
    }
}

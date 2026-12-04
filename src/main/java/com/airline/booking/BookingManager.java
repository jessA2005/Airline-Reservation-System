/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;
import java.util.ArrayList;
import java.util.List;
import com.airline.user.Passenger;
import com.airline.flight.Flight;
import com.airline.booking.exception.*;

/**
 *
 * @author yasmaan
 */


/****
 * METHODS
 * createBooking(), findBooking(), confirmBooking(), 
 * cancelBooking(), getBookingsForPassenger(), getBookingsForFlight(),
 * getAllBookings(), displayBookings(), displayPassengerBookings()
 * 
 * All failures are reported with exceptions (never printed), so the UI can
 * catch them and show the message in an Alert.
*/
public class BookingManager {
    private final List<Booking> bookings;
    private final SeatManager seatManager;
    
    public BookingManager() {
    this(new SeatManager());
    }
    
    public BookingManager(SeatManager seatManager) {
    if (seatManager == null) throw new IllegalArgumentException("SeatManager cannot be null.");
    this.bookings = new ArrayList<>();
    this.seatManager = seatManager;
    }
    
    public SeatManager getSeatManager() {
    return seatManager;
    }
    
    public Booking createBooking(Passenger passenger, Flight flight, Seat seat)
            throws SeatUnavailableException, InvalidBookingException {
        if (passenger == null) 
            throw new InvalidBookingException("Passenger is required.");
        
        if (flight == null) 
            throw new InvalidBookingException("Flight is required.");
        
        if (seat == null)
            throw new InvalidBookingException("Seat is required.");
        
        if (!seatManager.belongsTo(flight, seat))
            throw new InvalidBookingException("Seat " + seat.getSeatNumber() + " does not belong to flight " + flight.getFlightId() + ".");
        
        if (hasActiveBooking(passenger, flight))
            throw new InvalidBookingException("You already have an active booking on flight " + flight.getFlightId() + ".");
        
        if (!seat.reserve())
            throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " is not available.");
        
        Booking booking = new Booking(passenger, flight, seat);
        
        bookings.add(booking);
        return booking;
    }
    
    // pick the seat by its number
    public Booking createBooking(Passenger passenger, Flight flight, String seatNumber)
            throws SeatUnavailableException, InvalidBookingException {
        if (flight == null) throw new InvalidBookingException("Flight is required.");
        Seat seat = seatManager.findSeat(flight, seatNumber);
        if (seat == null)
            throw new InvalidBookingException("Seat " + seatNumber + " does not exist on flight " + flight.getFlightId() + ".");
        return createBooking(passenger, flight, seat);
    }
    
    public Booking findBooking(String bookingId) throws BookNotFoundException {
    if (bookingId != null) {
        for(Booking booking: bookings) {
        if(booking.getBookingId().equals(bookingId)) return booking;
        }
    }
    throw new BookNotFoundException("Booking not found: " + bookingId);
    }
    
    public Booking confirmBooking(String bookingId) throws BookNotFoundException, InvalidBookingException {
    Booking booking = findBooking(bookingId);
    booking.confirmBooking();
    return booking;
    }
    
    public Booking cancelBooking(String bookingId) throws BookNotFoundException, InvalidBookingException {
    Booking booking = findBooking(bookingId);
    booking.cancelBooking();
    return booking;
    }
    
    public boolean hasActiveBooking(Passenger passenger, Flight flight) {
    if (passenger == null || flight == null) return false;
    for (Booking booking : bookings) {
        if (booking.getStatus() != BookingStatus.CANCELLED
                && booking.isOwnedBy(passenger)
                && booking.getFlight().getFlightId().equals(flight.getFlightId())) return true;
    }
    return false;
    }
    
    public List<Booking> getBookingsForPassenger(Passenger passenger) {
    if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
    List<Booking> result = new ArrayList<>();
    for (Booking booking : bookings) {
        if (booking.isOwnedBy(passenger)) result.add(booking);
    }
    return List.copyOf(result);
    }
    
    public List<Booking> getBookingsForFlight(Flight flight) {
    if (flight == null) throw new IllegalArgumentException("Flight cannot be null.");
    List<Booking> result = new ArrayList<>();
    for (Booking booking : bookings) {
        if (booking.getFlight().getFlightId().equals(flight.getFlightId())) result.add(booking);
    }
    return List.copyOf(result);
    }
    
    public List<Booking> getAllBookings() {
    return List.copyOf(bookings);
    }
    
    // console helpers (kept for testing without the UI)
//    public void displayBookings() {
//    for(Booking booking: bookings) {
//    booking.displayInfo();
//    System.out.println("*********");
//    }
//    }
    
//    public void displayPassengerBookings(Passenger passenger) {
//    List<Booking> found = getBookingsForPassenger(passenger);
//    if (found.isEmpty()) {
//        System.out.println("No bookings found.");
//        return;
//    }
//    for (Booking booking : found) booking.displayInfo();
//    }
    
}

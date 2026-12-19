/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;
import java.util.ArrayList;
import java.util.List;
import com.airline.booking.pricing.PricingStrategy;
import com.airline.booking.pricing.FrequentFlyerPricingStrategy;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.InMemoryBookingRepository;
import com.airline.user.Passenger;
import com.airline.flight.Flight;
import com.airline.flight.FlightStatus;
import com.airline.booking.exception.*;
import java.time.LocalDateTime;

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
    private final BookingRepository repository;
    private final SeatManager seatManager;
    private final PricingStrategy pricingStrategy;

    public BookingManager() {
        this(new SeatManager());
    }

    public BookingManager(SeatManager seatManager) {
        this(seatManager, new InMemoryBookingRepository(), new FrequentFlyerPricingStrategy());
    }

    public BookingManager(SeatManager seatManager, BookingRepository repository, PricingStrategy pricingStrategy) {
        if (seatManager == null) throw new IllegalArgumentException("SeatManager cannot be null.");
        if (repository == null) throw new IllegalArgumentException("BookingRepository cannot be null.");
        if (pricingStrategy == null) throw new IllegalArgumentException("PricingStrategy cannot be null.");
        this.seatManager = seatManager;
        this.repository = repository;
        this.pricingStrategy = pricingStrategy;
    }

    public SeatManager getSeatManager() {
        return seatManager;
    }

    /** Calculates a displayed fare using the same strategy used by created bookings. */
    public double calculatePrice(Flight flight, SeatClass seatClass, Passenger passenger) {
        if (flight == null) throw new IllegalArgumentException("Flight cannot be null.");
        if (seatClass == null) throw new IllegalArgumentException("Seat class cannot be null.");
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
        return pricingStrategy.calculate(flight, new Seat("PRICE-PREVIEW", seatClass), passenger);
    }

    public double getDiscountRate(Passenger passenger) {
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
        return pricingStrategy.getDiscountRate(passenger);
    }

    public Booking createBooking(Passenger passenger, Flight flight, Seat seat)
            throws SeatUnavailableException, InvalidBookingException {

        if (passenger == null)
            throw new InvalidBookingException("Passenger is required.");

        if (flight == null)
            throw new InvalidBookingException("Flight is required.");

        if (flight.getStatus() == FlightStatus.CANCELLED)
            throw new InvalidBookingException("Cannot book a cancelled flight.");

        if (flight.getDepartureTime() != null
                && !flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new InvalidBookingException("Cannot book a flight whose departure time has passed.");
        }

        if (seat == null)
            throw new InvalidBookingException("Seat is required.");

        if (!seatManager.belongsTo(flight, seat))
            throw new InvalidBookingException("Seat " + seat.getSeatNumber() + " does not belong to flight " + flight.getFlightId() + ".");

        if (!seat.reserve())
            throw new SeatUnavailableException("Seat " + seat.getSeatNumber() + " is not available.");

        Booking booking = new Booking(passenger, flight, seat, pricingStrategy);
        repository.save(booking);
        return booking;
    }

    public Booking createBooking(Passenger passenger, Flight flight, String seatNumber)
            throws SeatUnavailableException, InvalidBookingException {
        if (flight == null) throw new InvalidBookingException("Flight is required.");
        Seat seat = seatManager.findSeat(flight, seatNumber);
        if (seat == null)
            throw new InvalidBookingException("Seat " + seatNumber + " does not exist on flight " + flight.getFlightId() + ".");
        return createBooking(passenger, flight, seat);
    }

    public Booking findBooking(String bookingId) throws BookNotFoundException {
        Booking booking = repository.findById(bookingId);
        if (booking == null) {
            throw new BookNotFoundException("Booking not found: " + bookingId);
        }
        return booking;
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
        for (Booking booking : repository.findByPassenger(passenger)) {
            if (booking.getStatus() != BookingStatus.CANCELLED
                    && booking.getFlight().getFlightId().equals(flight.getFlightId())) {
                return true;
            }
        }
        return false;
    }

    public List<Booking> getBookingsForPassenger(Passenger passenger) {
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
        return repository.findByPassenger(passenger);
    }

    public List<Booking> getBookingsForFlight(Flight flight) {
        if (flight == null) throw new IllegalArgumentException("Flight cannot be null.");
        return repository.findByFlight(flight);
    }

    public List<Booking> getAllBookings() {
        return repository.findAll();
    }
}

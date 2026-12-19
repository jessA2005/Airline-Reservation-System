package com.airline.system;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.BookingStatus;
import com.airline.booking.SeatManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.booking.exception.SeatUnavailableException;
import com.airline.flight.AirlineManager;
import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.flight.FlightManager;
import com.airline.flight.FlightStatus;
import com.airline.payment.Payment;
import com.airline.payment.PaymentManager;
import com.airline.payment.PaymentMethod;
import com.airline.system.event.BookingEventListener;
import com.airline.ticket.Ticket;
import com.airline.ticket.TicketManager;
import com.airline.ticket.TicketStatus;
import com.airline.user.Passenger;
import com.airline.user.UserManager;

/**
 * Single shared entry point for the UI.
 *
 * Every JavaFX controller should use {@code AirlineSystem.getInstance()} so
 * they all see the same data, instead of creating their own managers.
 *
 * It also coordinates flows that span several modules
 * (booking -> payment -> ticket, and cancel -> ticket -> refund).
 */
public final class AirlineSystem {

    private static AirlineSystem instance;
    private final List<BookingEventListener> listeners = new ArrayList<>();

    private final UserManager userManager;
    private final FlightManager flightManager;
    private final AirlineManager airlineManager;
    private final SeatManager seatManager;
    private final BookingManager bookingManager;
    private final TicketManager ticketManager;
    private final PaymentManager paymentManager;

    private AirlineSystem() {
        userManager = new UserManager();
        flightManager = new FlightManager();
        airlineManager = new AirlineManager();
        seatManager = new SeatManager();
        bookingManager = new BookingManager(seatManager);
        ticketManager = new TicketManager();
        paymentManager = new PaymentManager();
    }

    public static AirlineSystem getInstance() {
        if (instance == null) {
            instance = new AirlineSystem();
        }
        return instance;
    }

    /** Throws away all data and starts fresh (useful for tests / logout-reset). */
    public static void reset() {
        instance = new AirlineSystem();
    }

    // ---------- manager access ----------

    public UserManager getUserManager() { return userManager; }
    public FlightManager getFlightManager() { return flightManager; }
    public AirlineManager getAirlineManager() { return airlineManager; }
    public SeatManager getSeatManager() { return seatManager; }
    public BookingManager getBookingManager() { return bookingManager; }
    public TicketManager getTicketManager() { return ticketManager; }
    public PaymentManager getPaymentManager() { return paymentManager; }

    // ---------- booking flows ----------

    /** Registers a flight and creates its initial standard seat inventory. */
    public void addFlight(Flight flight) {
        flightManager.addFlight(flight);
        // A removed flight may have left old inventory under the same reusable flight ID.
        seatManager.removeSeats(flight);
        seatManager.initializeStandardSeatInventory(flight);
    }

    /** Cancels flights using a removed airport and invalidates their active bookings and tickets. */
    public int cancelFlightsUsingAirport(Airport airport)
            throws BookNotFoundException, InvalidBookingException {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null.");
        }

        List<Flight> affectedFlights = flightManager.getAllFlights().stream()
                .filter(flight -> flight.getStatus() != FlightStatus.CANCELLED)
                .filter(flight -> flight.getOrigin().getAirportCode().equalsIgnoreCase(airport.getAirportCode())
                        || flight.getDestination().getAirportCode().equalsIgnoreCase(airport.getAirportCode()))
                .toList();

        for (Flight flight : affectedFlights) {
            cancelFlightAndBookings(flight);
        }
        return affectedFlights.size();
    }

    /** Cancels a flight without deleting its history and invalidates its active bookings. */
    public void cancelFlight(String flightId) throws BookNotFoundException, InvalidBookingException {
        Flight flight = flightManager.findFlight(flightId);
        if (flight == null) {
            throw new IllegalArgumentException("Flight not found: " + flightId);
        }
        cancelFlightAndBookings(flight);
    }

    private void cancelFlightAndBookings(Flight flight)
            throws BookNotFoundException, InvalidBookingException {
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            return;
        }
        flight.cancel();
        for (Booking booking : bookingManager.getBookingsForFlight(flight)) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                continue;
            }

            bookingManager.cancelBooking(booking.getBookingId());
            Ticket ticket = ticketManager.findTicketByBooking(booking);
            if (ticket != null && ticket.getStatus() == TicketStatus.VALID) {
                ticket.cancelTicket();
            }

            boolean refunded = booking.getPaymentId() != null
                    && paymentManager.processRefund(booking.getPaymentId());
            for (BookingEventListener listener : List.copyOf(listeners)) {
                listener.onBookingCancelled(booking, refunded);
            }
        }
    }

    /** Step 1: reserve a seat. Booking is PENDING with its price already calculated. */
    public Booking bookSeat(Passenger passenger, Flight flight, String seatNumber)
            throws SeatUnavailableException, InvalidBookingException {
        return bookingManager.createBooking(passenger, flight, seatNumber);
    }

    public void addBookingEventListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Step 2: pay for a pending booking. On success the booking is CONFIRMED
     * and a ticket is issued. On failure the booking stays PENDING so the
     * user can retry with another payment method.
     */
    public Ticket payAndConfirm(String bookingId, PaymentMethod method)
            throws BookNotFoundException, InvalidBookingException {
        if (method == null) {
            throw new InvalidBookingException("Please choose a payment method.");
        }
        Booking booking = bookingManager.findBooking(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingException("Only pending bookings can be paid for (current status: "
                    + booking.getStatus() + ").");
        }

        Payment payment = new Payment("PAY-" + UUID.randomUUID(), booking.getTotalAmount());
        boolean paid = paymentManager.processPayment(payment, method);
        if (!paid) {
            throw new InvalidBookingException("Payment was declined. Please check your payment details and try again.");
        }

        booking.attachPayment(payment.getPaymentId());
        bookingManager.confirmBooking(bookingId);
        Ticket ticket = ticketManager.generateTicket(booking);

        for (BookingEventListener listener : List.copyOf(listeners)) {
            listener.onBookingConfirmed(booking, ticket);
        }
        return ticket;
    }

    /**
     * Cancels a passenger's booking, frees the seat, voids the ticket and
     * refunds the payment if there was one.
     *
     * @return true if a refund was issued, false if there was nothing to
     *         refund (unpaid booking) or the payment method isn't refundable
     */
    public boolean cancelBooking(Passenger requester, String bookingId)
            throws BookNotFoundException, InvalidBookingException {
        if (requester == null) {
            throw new IllegalArgumentException("Passenger cannot be null.");
        }
        Booking booking = requester.cancelBooking(bookingId, bookingManager);

        Ticket ticket = ticketManager.findTicketByBooking(booking);
        if (ticket != null && ticket.getStatus() == TicketStatus.VALID) {
            ticket.cancelTicket();
        }

        boolean refunded = false;
        if (booking.getPaymentId() != null) {
            refunded = paymentManager.processRefund(booking.getPaymentId());
        }

        for (BookingEventListener listener : List.copyOf(listeners)) {
            listener.onBookingCancelled(booking, refunded);
        }
        return refunded;
    }

    /** Ticket for a booking, or null if it hasn't been paid for yet. */
    public Ticket getTicket(Booking booking) {
        return ticketManager.findTicketByBooking(booking);
    }
}

package com.airline.system;

import java.util.UUID;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.BookingStatus;
import com.airline.booking.SeatManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.booking.exception.SeatUnavailableException;
import com.airline.flight.AirlineManager;
import com.airline.flight.Flight;
import com.airline.flight.FlightManager;
import com.airline.payment.Payment;
import com.airline.payment.PaymentManager;
import com.airline.payment.PaymentMethod;
import com.airline.ticket.Ticket;
import com.airline.ticket.TicketManager;
import com.airline.ticket.TicketStatus;
import com.airline.user.Passenger;
import com.airline.user.UserManager;


public final class AirlineSystem {

    private static AirlineSystem instance;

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

    public static synchronized AirlineSystem getInstance() {
        if (instance == null) {
            instance = new AirlineSystem();
        }
        return instance;
    }

    public static synchronized void reset() {
        instance = new AirlineSystem();
    }

    public UserManager getUserManager() { return userManager; }
    public FlightManager getFlightManager() { return flightManager; }
    public AirlineManager getAirlineManager() { return airlineManager; }
    public SeatManager getSeatManager() { return seatManager; }
    public BookingManager getBookingManager() { return bookingManager; }
    public TicketManager getTicketManager() { return ticketManager; }
    public PaymentManager getPaymentManager() { return paymentManager; }

    public Booking bookSeat(Passenger passenger, Flight flight, String seatNumber)
            throws SeatUnavailableException, InvalidBookingException {
        return bookingManager.createBooking(passenger, flight, seatNumber);
    }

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
        return ticketManager.generateTicket(booking);
    }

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

        if (booking.getPaymentId() != null) {
            return paymentManager.processRefund(booking.getPaymentId());
        }
        return false;
    }

    /** Ticket for a booking, or null if it hasn't been paid for yet. */
    public Ticket getTicket(Booking booking) {
        return ticketManager.findTicketByBooking(booking);
    }
}

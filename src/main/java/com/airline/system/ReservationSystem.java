package com.airline.system;

import com.airline.booking.BookingManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.flight.FlightManager;
import com.airline.flight.AirlineManager;
import com.airline.payment.PaymentManager;
import com.airline.ticket.TicketManager;
import com.airline.user.User;
import com.airline.user.UserManager;
import com.airline.flight.Flight;
import java.util.List;
import com.airline.ticket.Ticket;
import com.airline.booking.Seat;
import com.airline.user.Passenger;
import com.airline.booking.Booking;

public class ReservationSystem {
    private final UserManager userManager;
    private final FlightManager flightManager;
    private final BookingManager bookingManager;
    private final PaymentManager paymentManager;
    private final AirlineManager airlineManager;
    private final TicketManager ticketManager;

    public ReservationSystem() {
        userManager = new UserManager();
        flightManager = new FlightManager();
        bookingManager = new BookingManager();
        paymentManager = new PaymentManager();
        airlineManager = new AirlineManager();
        ticketManager = new TicketManager();
    }

    public UserManager getUserManager() {
        return userManager;
    }

    public FlightManager getFlightManager() {
        return flightManager;
    }

    public BookingManager getBookingManager() {
        return bookingManager;
    }

    public PaymentManager getPaymentManager() {
        return paymentManager;
    }

    public AirlineManager getAirlineManager() {
        return airlineManager;
    }

    public TicketManager getTicketManager() {
        return ticketManager;
    }
}

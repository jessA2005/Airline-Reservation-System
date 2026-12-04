package com.airline.system;

import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.booking.Seat;
import com.airline.booking.SeatClass;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.payment.CreditCardPayment;
import com.airline.ticket.Ticket;
import com.airline.ticket.TicketStatus;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirlineSystemTest {

    private AirlineSystem airlineSystem;
    private Passenger passenger;
    private DomesticFlight flight;
    private Seat seat;

    @BeforeEach
    void setUp() {
        AirlineSystem.reset();
        airlineSystem = AirlineSystem.getInstance();

        passenger = new StandardPassenger(
                "Test Passenger", "passenger@example.com", "test-password",
                "P1234567", "01012345678");
        Airport origin = new Airport("CAI", "Cairo International", "Cairo", "Egypt");
        Airport destination = new Airport("LXR", "Luxor International", "Luxor", "Egypt");
        flight = new DomesticFlight("MS101", 100.0, origin, destination, 10.0);
        seat = new Seat("1A", SeatClass.ECONOMY);

        airlineSystem.getFlightManager().addFlight(flight);
        airlineSystem.getSeatManager().addSeat(flight, seat);
    }

    @Test
    void bookingManagerCreatesPendingBookingAndReservesSeat() throws Exception {
        Booking booking = airlineSystem.getBookingManager().createBooking(passenger, flight, "1A");

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertFalse(seat.isAvailable());
        assertEquals(flight.calculatePrice() * SeatClass.ECONOMY.getPriceMultiplier(),
                booking.getTotalAmount(), 0.001);
    }

    @Test
    void successfulPaymentConfirmsBookingAndCreatesTicket() throws Exception {
        Booking booking = airlineSystem.getBookingManager().createBooking(passenger, flight, "1A");

        Ticket ticket = airlineSystem.payAndConfirm(booking.getBookingId(),
                new CreditCardPayment("1234567812345678", "Test Passenger"));

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertNotNull(booking.getPaymentId());
        assertEquals(TicketStatus.VALID, ticket.getStatus());
        assertSame(booking, ticket.getBooking());
        assertNotNull(airlineSystem.getPaymentManager().findPayment(booking.getPaymentId()));
    }

    @Test
    void declinedPaymentLeavesBookingPendingAndDoesNotCreateTicket() throws Exception {
        Booking booking = airlineSystem.getBookingManager().createBooking(passenger, flight, "1A");

        assertThrows(InvalidBookingException.class, () -> airlineSystem.payAndConfirm(
                booking.getBookingId(), new CreditCardPayment("1234", "Test Passenger")));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertNull(booking.getPaymentId());
        assertTrue(airlineSystem.getTicketManager().getAllTickets().isEmpty());
        assertFalse(seat.isAvailable());
    }

    @Test
    void cancellationReleasesSeatCancelsTicketAndRefundsPayment() throws Exception {
        Booking booking = airlineSystem.getBookingManager().createBooking(passenger, flight, "1A");
        Ticket ticket = airlineSystem.payAndConfirm(booking.getBookingId(),
                new CreditCardPayment("1234567812345678", "Test Passenger"));

        boolean refunded = airlineSystem.cancelBooking(passenger, booking.getBookingId());

        assertTrue(refunded);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
        assertTrue(seat.isAvailable());
    }

    @Test
    void anotherPassengerCannotCancelBooking() throws Exception {
        Booking booking = airlineSystem.getBookingManager().createBooking(passenger, flight, "1A");
        Passenger otherPassenger = new StandardPassenger(
                "Other Passenger", "other@example.com", "other-password",
                "P7654321", "01098765432");

        assertThrows(InvalidBookingException.class,
                () -> airlineSystem.cancelBooking(otherPassenger, booking.getBookingId()));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertFalse(seat.isAvailable());
    }
}

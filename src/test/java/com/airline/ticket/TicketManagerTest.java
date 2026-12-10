package com.airline.ticket;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.Seat;
import com.airline.booking.SeatClass;
import com.airline.booking.SeatManager;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TicketManagerTest {
    private TicketManager ticketManager;
    private Booking booking;

    @BeforeEach
    void setUp() throws Exception {
        ticketManager = new TicketManager();
        Passenger passenger = new StandardPassenger("Passenger", "p@example.com", "secret", "P1234567", "+201001234567");
        DomesticFlight flight = new DomesticFlight("F1", 100, new Airport("CAI", "Cairo", "Cairo", "Egypt"),new Airport("LXR", "Luxor", "Luxor", "Egypt"), 10);
        SeatManager seatManager = new SeatManager();
        Seat seat = new Seat("1A", SeatClass.ECONOMY);
        seatManager.addSeat(flight, seat);
        booking = new BookingManager(seatManager).createBooking(passenger, flight, "1A");
    }

    @Test
    void generatesUniqueValidTicketAndFindsItByIdAndBooking() {
        Ticket ticket = ticketManager.generateTicket(booking);

        assertTrue(ticket.getTicketId().startsWith("TKT-"));
        assertEquals(TicketStatus.VALID, ticket.getStatus());
        assertSame(ticket, ticketManager.findTicket(ticket.getTicketId()));
        assertSame(ticket, ticketManager.findTicketByBooking(booking));
    }

    @Test
    void generatingAgainReturnsExistingValidTicket() {
        Ticket first = ticketManager.generateTicket(booking);

        assertSame(first, ticketManager.generateTicket(booking));
        assertEquals(1, ticketManager.getAllTickets().size());
    }

    @Test
    void cancelledTicketCanBeReissuedAndLatestTicketIsFound() {
        Ticket first = ticketManager.generateTicket(booking);
        ticketManager.cancelTicket(first.getTicketId());

        Ticket second = ticketManager.generateTicket(booking);

        assertNotSame(first, second);
        assertEquals(TicketStatus.CANCELLED, first.getStatus());
        assertEquals(TicketStatus.VALID, second.getStatus());
        assertSame(second, ticketManager.findTicketByBooking(booking));
    }

    @Test
    void rejectsInvalidBookingAndUnknownTicketOperations() {
        assertThrows(IllegalArgumentException.class, () -> ticketManager.generateTicket(null));
        assertNull(ticketManager.findTicket(null));
        assertNull(ticketManager.findTicketByBooking(null));
        assertThrows(IllegalArgumentException.class, () -> ticketManager.cancelTicket("missing"));
        assertThrows(IllegalArgumentException.class, () -> ticketManager.displayTicket("missing"));
    }

    @Test
    void ticketCannotBeConstructedWithoutIdOrBookingAndCannotCancelTwice() {
        assertThrows(IllegalArgumentException.class, () -> new Ticket(null, booking));
        assertThrows(IllegalArgumentException.class, () -> new Ticket("TKT-1", null));

        Ticket ticket = new Ticket("TKT-1", booking);
        ticket.cancelTicket();
        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
        assertThrows(IllegalStateException.class, ticket::cancelTicket);
    }
}

package com.airline.ticket;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.airline.booking.Booking;

public class TicketManager {
    private final List<Ticket> tickets = new ArrayList<>();

    /** Defensive snapshot for ticket history screens. */
    public List<Ticket> getAllTickets() {
        return List.copyOf(tickets);
    }

    public Ticket generateTicket(Booking booking) {
        if (booking == null || booking.getFlight() == null || booking.getSeat() == null) {
            throw new IllegalArgumentException("Booking, flight, and seat must not be null");
        }

        Ticket existing = findTicketByBooking(booking);
        if (existing != null && existing.getStatus() == TicketStatus.VALID) {
            return existing;
        }

        String ticketId = "TKT-" + UUID.randomUUID();
        Ticket newTicket = new Ticket(ticketId, booking);
        tickets.add(newTicket);
        return newTicket;
    }

    public Ticket findTicket(String ticketId) {
        if (ticketId == null) {
            return null;
        }
        for (Ticket t : tickets) {
            if (t.getTicketId().equals(ticketId)) {
                return t;
            }
        }
        return null;
    }

    public Ticket findTicketByBooking(Booking booking) {
        if (booking == null) {
            return null;
        }
        /*  to read the latest booking of a ticket in case of having multiple tickets with the same booking */
        for (int i = tickets.size() - 1; i >= 0; i--) {
            Ticket t = tickets.get(i);
            if (t.getBooking().equals(booking)) {   //equals requires overriding it in Booking
                return t;
            }
        }
        return null;
    }

    public void cancelTicket(String ticketId) {
        Ticket ticket = findTicket(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket not found");
        }
        ticket.cancelTicket();
    }

    /** Legacy console presentation; use findTicket() and render the returned ticket in the UI. */
    @Deprecated
    public void displayTicket(String ticketId) {
        Ticket ticket = findTicket(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket not found");
        }
        ticket.displayInfo();
    }
}

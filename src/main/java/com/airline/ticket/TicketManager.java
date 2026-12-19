package com.airline.ticket;

import java.util.List;
import java.util.UUID;

import com.airline.booking.Booking;
import com.airline.ticket.repository.InMemoryTicketRepository;
import com.airline.ticket.repository.TicketRepository;

public class TicketManager {
    private final TicketRepository repository;

    public TicketManager() {
        this(new InMemoryTicketRepository());
    }

    public TicketManager(TicketRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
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
        repository.save(newTicket);
        return newTicket;
    }

    public Ticket findTicket(String ticketId) {
        return repository.findById(ticketId);
    }

    public Ticket findTicketByBooking(Booking booking) {
        return repository.findLatestByBooking(booking);
    }

    public List<Ticket> getAllTickets() {
        return repository.findAll();
    }

    public void cancelTicket(String ticketId) {
        Ticket ticket = findTicket(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket not found");
        }
        ticket.cancelTicket();
        repository.save(ticket);
    }

    /** Legacy console presentation; use findTicket() and render the returned ticket in the UI. */
    @Deprecated
    public void displayTicket(String ticketId) {
        Ticket ticket = findTicket(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket not found");
        }
    }
}

package com.airline.ticket.repository;

import java.util.ArrayList;
import java.util.List;

import com.airline.booking.Booking;
import com.airline.ticket.Ticket;

public class InMemoryTicketRepository implements TicketRepository {
    private final List<Ticket> tickets = new ArrayList<>();

    @Override
    public void save(Ticket ticket) {
        if(ticket == null) {
            throw new IllegalArgumentException("Tickets can't be null");
        }
        tickets.add(ticket);
    }

    @Override
    public Ticket findById(String ticketId) {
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

    @Override
    public Ticket findLatestByBooking(Booking booking) {
                if (booking == null) {
            return null;
        }
        for (int i = tickets.size() - 1; i >= 0; i--) {
            Ticket t = tickets.get(i);
            if (t.getBooking().equals(booking)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public List<Ticket> findAll() {
        return List.copyOf(tickets);
    }
}

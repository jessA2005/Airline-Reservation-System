package com.airline.ticket.repository;

import java.util.List;

import com.airline.booking.Booking;
import com.airline.ticket.Ticket;

public interface TicketRepository {
    void save(Ticket ticket);
    Ticket findById(String ticketId);
    Ticket findLatestByBooking(Booking booking);
    List<Ticket> findAll();
}

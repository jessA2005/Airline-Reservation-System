package com.airline.system.event;

import com.airline.booking.Booking;
import com.airline.ticket.Ticket;

public interface BookingEventListener {
    void onBookingConfirmed(Booking booking, Ticket ticket);

    void onBookingCancelled(Booking booking, boolean refunded);
}

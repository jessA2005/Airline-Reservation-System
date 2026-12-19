package com.airline.system.event;

import com.airline.booking.Booking;
import com.airline.ticket.Ticket;
import com.airline.user.FrequentFlyerPassenger;

public class LoyaltyPointsListener implements BookingEventListener {
    private int earnedPoints; 

    @Override
    public void onBookingConfirmed(Booking booking, Ticket ticket) {
        if(booking.getPassenger() instanceof FrequentFlyerPassenger) {
            earnedPoints = (int) (booking.getTotalAmount() / 10);
            if(earnedPoints > 0) {
                ((FrequentFlyerPassenger) booking.getPassenger()).addPoints(earnedPoints);
            }
        }
    }

    public void onBookingCancelled(Booking booking, boolean refunded) {
        if(refunded == true && earnedPoints > 0) {
            ((FrequentFlyerPassenger) booking.getPassenger()).redeemPoints(earnedPoints);
        }
    }
}

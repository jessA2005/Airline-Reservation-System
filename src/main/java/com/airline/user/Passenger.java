package com.airline.user;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import java.util.List;

public abstract class Passenger extends User {

    protected String passportNumber;
    protected String phoneNumber;

    public Passenger(
            int userId,
            String name,
            String email,
            String password,
            String passportNumber,
            String phoneNumber) {

        super(userId, name, email, password);

        if (passportNumber == null || passportNumber.isEmpty()) {
            throw new IllegalArgumentException("Invalid Passport number.");
        }
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            throw new IllegalArgumentException("Invalid Phone number.");
        }

        this.passportNumber = passportNumber;
        this.phoneNumber = phoneNumber;
    }

    public void viewBookings(BookingManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("BookingManager cannot be null.");
        }

        try {
            manager.displayPassengerBookings(this);
        } catch (Exception e) {
            System.out.println("Error viewing bookings: " + e.getMessage());
        }
    }

    public List<Booking> getBookings(BookingManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("BookingManager cannot be null.");
        }
        return manager.getBookingsForPassenger(this);
    }

    /**
     * Cancels one of this passenger's own bookings.
     * Throws instead of printing so the UI can show the reason in a dialog.
     */
    public Booking cancelBooking(
            String bookingId,
            BookingManager manager) throws BookNotFoundException, InvalidBookingException {

        if (bookingId == null || bookingId.isEmpty()) {
            throw new IllegalArgumentException("Invalid booking ID.");
        }
        if (manager == null) {
            throw new IllegalArgumentException("BookingManager cannot be null.");
        }

        Booking booking = manager.findBooking(bookingId);

        if (!booking.isOwnedBy(this)) {
            throw new InvalidBookingException("You cannot cancel this booking.");
        }

        return manager.cancelBooking(bookingId);
    }

    public abstract void displayInfo();

    public String getPassportNumber() {
        return passportNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}

package com.airline.user;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import java.util.List;

public abstract class Passenger extends User {

    // Keep the accepted passport format broad across countries, while rejecting
    // obviously incomplete values such as "123".
    private static final int MIN_PASSPORT_LENGTH = 6;
    private static final int MAX_PASSPORT_LENGTH = 20;
    private static final String PASSPORT_PATTERN = "[A-Za-z0-9]+";
    // E.164 allows at most 15 digits. Spaces, parentheses, dots and hyphens are
    // accepted for readability, then removed before validating the digit count.
    private static final String PHONE_DIGITS_PATTERN = "\\+?[0-9]{7,15}";

    protected String passportNumber;
    protected String phoneNumber;

    public Passenger(
            String name,
            String email,
            String password,
            String passportNumber,
            String phoneNumber) {

        super(name, email, password);

        String normalizedPassport = passportNumber == null ? "" : passportNumber.trim();
        if (normalizedPassport.length() < MIN_PASSPORT_LENGTH
                || normalizedPassport.length() > MAX_PASSPORT_LENGTH
                || !normalizedPassport.matches(PASSPORT_PATTERN)) {
            throw new IllegalArgumentException(
                    "Passport number must be 6–20 letters or digits.");
        }

        String normalizedPhone = phoneNumber == null ? "" : phoneNumber.trim();
        String compactPhone = normalizedPhone.replaceAll("[\\s().-]", "");
        if (!compactPhone.matches(PHONE_DIGITS_PATTERN)) {
            throw new IllegalArgumentException(
                    "Phone number must contain 7–15 digits and may start with +.");
        }

        this.passportNumber = normalizedPassport;
        this.phoneNumber = normalizedPhone;
    }

    
    public List<Booking> getBookings(BookingManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("BookingManager cannot be null.");
        }
        return manager.getBookingsForPassenger(this);
    }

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

    public abstract String displayInfo();

    public String getPassportNumber() {
        return passportNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}

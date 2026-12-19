package com.airline.booking;

import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.exception.InvalidBookingException;
import com.airline.booking.exception.SeatUnavailableException;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingManagerTest {
    private SeatManager seatManager;
    private BookingManager bookingManager;
    private Passenger passenger;
    private Passenger otherPassenger;
    private DomesticFlight flight;
    private Seat seat;

    @BeforeEach
    void setUp() {
        seatManager = new SeatManager();
        bookingManager = new BookingManager(seatManager);
        passenger = passenger("someone@example.com");
        otherPassenger = passenger("someother@example.com");
        flight = flight("FL100");
        seat = new Seat("1A", SeatClass.ECONOMY);
        seatManager.addSeat(flight, seat);
    }

    @Test
    void createsPendingBookingAndReservesSeat() throws Exception {
        Booking booking = bookingManager.createBooking(passenger, flight, "1A");
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertFalse(seat.isAvailable());
        assertEquals(booking, bookingManager.findBooking(booking.getBookingId()));
        assertEquals(110.0, booking.getTotalAmount() * SeatClass.ECONOMY.getPriceMultiplier(), 0.001);
    }

    @Test
    void rejectsNullArgumentsAndUnknownSeat() {
        assertThrows(InvalidBookingException.class, () -> bookingManager.createBooking(null, flight, "1A"));
        assertThrows(InvalidBookingException.class, () -> bookingManager.createBooking(passenger, null, "1A"));
        assertThrows(InvalidBookingException.class, () -> bookingManager.createBooking(passenger, flight, (Seat) null));
        assertThrows(InvalidBookingException.class, () -> bookingManager.createBooking(passenger, flight, "9Z"));
    }

    @Test
    void rejectsBookingPastDepartureWithoutReservingSeat() {
        LocalDateTime departure = LocalDateTime.now().minusHours(2);
        DomesticFlight pastFlight = new DomesticFlight("PAST-100", 100, flight.getOrigin(),
                flight.getDestination(), 10, departure, departure.plusHours(1));
        Seat pastFlightSeat = new Seat("1A", SeatClass.ECONOMY);
        seatManager.addSeat(pastFlight, pastFlightSeat);

        assertThrows(InvalidBookingException.class,
                () -> bookingManager.createBooking(passenger, pastFlight, "1A"));
        assertTrue(pastFlightSeat.isAvailable());
        assertTrue(bookingManager.getBookingsForFlight(pastFlight).isEmpty());
    }

    @Test
    void cancelledFlightCannotBeBooked() {
        flight.cancel();

        assertThrows(InvalidBookingException.class,
                () -> bookingManager.createBooking(passenger, flight, "1A"));
        assertTrue(bookingManager.getBookingsForFlight(flight).isEmpty());
        assertTrue(seat.isAvailable());
    }

    @Test
    void rejectsSeatThatIsNotTheRegisteredSeatInstance() {
        Seat impostor = new Seat("1A", SeatClass.ECONOMY);

        assertThrows(InvalidBookingException.class,
                () -> bookingManager.createBooking(passenger, flight, impostor));
        assertTrue(seat.isAvailable());
    }

    @Test
    void rejectsAlreadyReservedSeat() throws Exception {
        bookingManager.createBooking(passenger, flight, "1A");

        assertThrows(SeatUnavailableException.class,
                () -> bookingManager.createBooking(otherPassenger, flight, "1A"));
    }

    @Test
    void allowsPassengerToBookMultipleAvailableSeatsOnSameFlight() throws Exception {
        Seat secondSeat = new Seat("1B", SeatClass.BUSINESS);
        seatManager.addSeat(flight, secondSeat);
        Booking first = bookingManager.createBooking(passenger, flight, "1A");
        Booking second = bookingManager.createBooking(passenger, flight, "1B");

        assertNotEquals(first.getBookingId(), second.getBookingId());
        assertFalse(seat.isAvailable());
        assertFalse(secondSeat.isAvailable());
        assertEquals(2, bookingManager.getBookingsForPassenger(passenger).size());
    }

    @Test
    void cancellationReleasesSeatAndAllowsPassengerToRebook() throws Exception {
        Booking first = bookingManager.createBooking(passenger, flight, "1A");
        bookingManager.cancelBooking(first.getBookingId());

        assertTrue(seat.isAvailable());
        Booking second = bookingManager.createBooking(passenger, flight, "1A");
        assertNotEquals(first.getBookingId(), second.getBookingId());
        assertFalse(seat.isAvailable());
    }

    @Test
    void cancellingConfirmedBookingChangesStatusAndReleasesItsSeat() throws Exception {
        Booking booking = bookingManager.createBooking(passenger, flight, "1A");
        bookingManager.confirmBooking(booking.getBookingId());

        Booking cancelled = bookingManager.cancelBooking(booking.getBookingId());

        assertSame(booking, cancelled);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertTrue(seat.isAvailable());
    }

    @Test
    void onlyPendingBookingCanBeConfirmedAndSeatMustBeReserved() throws Exception {
        Booking booking = bookingManager.createBooking(passenger, flight, "1A");
        assertSame(booking, bookingManager.confirmBooking(booking.getBookingId()));
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertThrows(InvalidBookingException.class, () -> booking.confirmBooking());

        Booking unreserved = new Booking(otherPassenger, flight, new Seat("2A", SeatClass.ECONOMY));
        assertThrows(InvalidBookingException.class, unreserved::confirmBooking);
    }

    @Test
    void rejectsUnknownBookingAndNullPassengerQueries() {
        assertThrows(BookNotFoundException.class, () -> bookingManager.findBooking("missing"));
        assertThrows(BookNotFoundException.class, () -> bookingManager.findBooking(null));
        assertThrows(IllegalArgumentException.class, () -> bookingManager.getBookingsForPassenger(null));
        assertThrows(IllegalArgumentException.class, () -> bookingManager.getBookingsForFlight(null));
    }

    @Test
    void queriesBookingsByPassengerAndFlightAndReturnsImmutable() throws Exception {
        Booking first = bookingManager.createBooking(passenger, flight, "1A");
        DomesticFlight otherFlight = flight("FL200");
        Seat otherSeat = new Seat("1A", SeatClass.ECONOMY);
        seatManager.addSeat(otherFlight, otherSeat);
        Booking second = bookingManager.createBooking(otherPassenger, otherFlight, "1A");

        assertEquals(java.util.List.of(first), bookingManager.getBookingsForPassenger(passenger));
        assertEquals(java.util.List.of(first), bookingManager.getBookingsForFlight(flight));
        assertEquals(2, bookingManager.getAllBookings().size());
        assertThrows(UnsupportedOperationException.class, () -> bookingManager.getAllBookings().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> bookingManager.getBookingsForPassenger(passenger).clear());
        assertNotSame(first, second);
    }

    @Test
    void ownershipUsesPassengerPassport() {
        Passenger samePassport = new StandardPassenger(
                "Different account", "third@example.com", "secret", passenger.getPassportNumber(), "+201001234567");
        Booking booking = new Booking(passenger, flight, seat);

        assertTrue(booking.isOwnedBy(samePassport));
        assertFalse(booking.isOwnedBy(null));
    }

    private static Passenger passenger(String email) {
        String passport = ("P" + email.replaceAll("[^A-Za-z0-9]", ""));
        passport = passport.substring(0, Math.min(20, passport.length()));
        return new StandardPassenger("Passenger", email, "secret", passport, "+20 100 123 4567");
    }

    private static DomesticFlight flight(String id) {
        Airport from = new Airport("CAI", "Cairo", "Cairo", "Egypt");
        Airport to = new Airport("LXR", "Luxor", "Luxor", "Egypt");
        return new DomesticFlight(id, 100.0, from, to, 10.0);
    }
}

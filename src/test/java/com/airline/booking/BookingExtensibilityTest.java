/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.airline.booking;

/**
 *
 * @author yasmaan
 */
import com.airline.booking.pricing.PricingStrategy;
import com.airline.booking.exception.BookNotFoundException;
import com.airline.booking.pricing.StandardPricingStrategy;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.InMemoryBookingRepository;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.flight.Flight;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingExtensibilityTest {

    private SeatManager seatManager;
    private Flight flight;
    private Seat economySeat;
    private Seat businessSeat;
    private Passenger standardPassenger;
    private Passenger frequentFlyer;

    @BeforeEach
    void setUp() {
        seatManager = new SeatManager();
        Airport cairo = new Airport("CAI", "Cairo International", "Cairo", "Egypt");
        Airport alex = new Airport("HBE", "Borg El Arab", "Alexandria", "Egypt");
        // basePrice (1000) + domesticTax (200) = 1200.0
        flight = new DomesticFlight("MS101", 1000.0, cairo, alex, 200.0);

        economySeat = new Seat("10A", SeatClass.ECONOMY);
        businessSeat = new Seat("2A", SeatClass.BUSINESS);
        seatManager.addSeat(flight, economySeat);
        seatManager.addSeat(flight, businessSeat);

        standardPassenger = new StandardPassenger(
                "Sara Ali", "sara@mail.com", "secret123", "A1234567", "+201001234567");
        frequentFlyer = new FrequentFlyerPassenger(
                "Omar Hassan", "omar@mail.com", "secret123", "B7654321", "+201007654321", 500, "Gold");
    }

    @Test
    void customDiscountPricingStrategyAppliesWithoutModifyingBooking() throws Exception {
        // 20% discount for FrequentFlyerPassenger, standard price for everyone else
        PricingStrategy frequentFlyerDiscount = (f, s, p) -> {
            double standard = new StandardPricingStrategy().calculate(f, s, p);
            return (p instanceof FrequentFlyerPassenger) ? standard * 0.80 : standard;
        };

        BookingRepository repo = new InMemoryBookingRepository();
        BookingManager manager = new BookingManager(seatManager, repo, frequentFlyerDiscount);

        Booking flyerBooking = manager.createBooking(frequentFlyer, flight, businessSeat);
        Booking standardBooking = manager.createBooking(standardPassenger, flight, economySeat);

        // Busin: 1200*1.75= 2100.0 -> with 20% discount => 1680.0
        assertEquals(1680.0, flyerBooking.getTotalAmount(), 0.001);
        // Econ.: 1200 *1.0 = 1200.0(no discount)
        assertEquals(1200.0, standardBooking.getTotalAmount(), 0.001);
    }

    @Test
    void defaultBookingPricingAppliesFrequentFlyerTierDiscounts() throws Exception {
        BookingManager manager = new BookingManager(seatManager);
        Seat bronzeSeat = new Seat("3A", SeatClass.ECONOMY);
        Seat platinumSeat = new Seat("3B", SeatClass.ECONOMY);
        seatManager.addSeat(flight, bronzeSeat);
        seatManager.addSeat(flight, platinumSeat);
        Passenger bronze = new FrequentFlyerPassenger(
                "Bronze Flyer", "bronze@example.com", "secret123", "C7654321",
                "+201001234567", 0, "Bronze");
        Passenger platinum = new FrequentFlyerPassenger(
                "Platinum Flyer", "platinum@example.com", "secret123", "D7654321",
                "+201001234568", 0, "Platinum");

        Booking bronzeBooking = manager.createBooking(bronze, flight, bronzeSeat);
        Booking goldBooking = manager.createBooking(frequentFlyer, flight, economySeat);
        Booking platinumBooking = manager.createBooking(platinum, flight, platinumSeat);
        Booking standardBooking = manager.createBooking(standardPassenger, flight, businessSeat);

        assertEquals(1140.0, bronzeBooking.getTotalAmount(), 0.001);
        assertEquals(1080.0, goldBooking.getTotalAmount(), 0.001);
        assertEquals(1020.0, platinumBooking.getTotalAmount(), 0.001);
        assertEquals(2100.0, standardBooking.getTotalAmount(), 0.001);
        assertEquals(0.10, manager.getDiscountRate(frequentFlyer), 0.001);
    }

    @Test
    void injectedBookingRepositoryStoresAndQueriesBookings() throws Exception {
        BookingRepository repo = new InMemoryBookingRepository();
        BookingManager manager = new BookingManager(seatManager, repo, new StandardPricingStrategy());

        Booking booking = manager.createBooking(standardPassenger, flight, economySeat);

        assertSame(booking, repo.findById(booking.getBookingId()));
        assertEquals(1, repo.findAll().size());
        assertEquals(1, repo.findByPassenger(standardPassenger).size());
        assertEquals(1, repo.findByFlight(flight).size());
        assertSame(booking, manager.findBooking(booking.getBookingId()));
    }

    @Test
    void bookingRejectsNullPricingStrategy() {
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(standardPassenger, flight, economySeat, null));
    }

    @Test
    void bookingManagerRejectsNullDependencies() {
        BookingRepository repo = new InMemoryBookingRepository();
        PricingStrategy strategy = new StandardPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> new BookingManager(null, repo, strategy));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingManager(seatManager, null, strategy));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingManager(seatManager, repo, null));
    }
}

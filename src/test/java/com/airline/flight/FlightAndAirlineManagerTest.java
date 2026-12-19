package com.airline.flight;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.airline.booking.Booking;
import com.airline.booking.BookingStatus;
import com.airline.booking.Seat;
import com.airline.system.AirlineSystem;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlightAndAirlineManagerTest {
    private FlightManager flightManager;
    private Airport cairo;
    private Airport luxor;
    private Airport alexandria;

    @BeforeEach
    void setUp() {
        flightManager = new FlightManager();
        cairo = new Airport("CAI", "Cairo International", "Cairo", "Egypt");
        luxor = new Airport("LXR", "Luxor International", "Luxor", "Egypt");
        alexandria = new Airport("HBE", "Borg El Arab", "Alexandria", "Egypt");
    }

    @Test
    void domesticAndInternationalPricesIncludeTheirTaxes() {
        DomesticFlight domestic = new DomesticFlight("D1", 100, cairo, luxor, 15);
        InternationalFlight international = new InternationalFlight(
                "I1", 200, cairo, alexandria, 30, "Visa required");

        assertEquals(115, domestic.calculatePrice(), 0.001);
        assertEquals(230, international.calculatePrice(), 0.001);
    }

    @Test
    void validatesFlightIdentityPriceAndRoute() {
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight(" ", 1, cairo, luxor, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("D", -1, cairo, luxor, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("D", 1, cairo, cairo, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new DomesticFlight("D", 1, cairo, luxor, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new InternationalFlight("I", 1, cairo, luxor, 0, " "));
    }

    @Test
    void scheduleRequiresArrivalAfterDeparture() {
        LocalDateTime departure = LocalDateTime.of(2027, 1, 1, 10, 0);
        LocalDateTime arrival = departure.plusHours(2);
        DomesticFlight flight = new DomesticFlight("D1", 100, cairo, luxor, 10,
                departure, arrival);

        assertEquals(departure, flight.getDepartureTime());
        assertEquals(arrival, flight.getArrivalTime());
        assertThrows(IllegalArgumentException.class, () -> flight.setSchedule(arrival, departure));
        assertThrows(IllegalArgumentException.class, () -> flight.setSchedule(null, arrival));
        assertEquals(departure, flight.getDepartureTime());
    }

    @Test
    void flightCanTransitionFromScheduledToCancelled() {
        Flight flight = new DomesticFlight("CANCEL-1", 100, cairo, luxor, 10);

        assertEquals(FlightStatus.SCHEDULED, flight.getStatus());

        flight.cancel();

        assertEquals(FlightStatus.CANCELLED, flight.getStatus());
    }

    @Test
    void removingAirportCancelsConfirmedFlightBookingAndReleasesSeat() throws Exception {
        AirlineSystem.reset();
        AirlineSystem system = AirlineSystem.getInstance();
        Flight affected = new DomesticFlight("AIRPORT-REMOVE-1", 100, cairo, luxor, 10);
        system.addFlight(affected);
        Passenger passenger = new StandardPassenger(
                "Test Passenger", "airport-cancel@example.com", "secret", "TESTPASSPORT1", "+201001234567");
        Booking booking = system.bookSeat(passenger, affected, "1A");
        system.getBookingManager().confirmBooking(booking.getBookingId());
        Seat reservedSeat = system.getSeatManager().findSeat(affected, "1A");
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertFalse(reservedSeat.isAvailable());

        int cancelledCount = system.cancelFlightsUsingAirport(cairo);

        assertEquals(1, cancelledCount);
        assertEquals(FlightStatus.CANCELLED, affected.getStatus());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertTrue(reservedSeat.isAvailable());
        assertSame(affected, system.getFlightManager().findFlight(affected.getFlightId()));
    }

    @Test
    void findsFlightsWithoutCaseSensitivityAndRejectsDuplicateIds() {
        Flight flight = new DomesticFlight("MS101", 100, cairo, luxor, 10);
        flightManager.addFlight(flight);

        assertSame(flight, flightManager.findFlight("ms101"));
        assertThrows(IllegalArgumentException.class,
                () -> flightManager.addFlight(new DomesticFlight("MS101", 120, cairo, luxor, 10)));
        assertThrows(IllegalArgumentException.class, () -> flightManager.addFlight(null));
    }

    @Test
    void rejectsAddingFlightWithPastDeparture() {
        LocalDateTime departure = LocalDateTime.now().minusHours(2);
        Flight pastFlight = new DomesticFlight("PAST-1", 100, cairo, luxor, 10,
                departure, departure.plusHours(1));

        assertThrows(IllegalArgumentException.class, () -> flightManager.addFlight(pastFlight));
        assertNull(flightManager.findFlight("PAST-1"));
    }

    @Test
    void searchesByAirportCodeOrCityAndReturnsOnlyMatchingRoute() {
        Flight cairoLuxor = new DomesticFlight("D1", 100, cairo, luxor, 10);
        Flight cairoAlex = new DomesticFlight("D2", 100, cairo, alexandria, 10);
        flightManager.addFlight(cairoLuxor);
        flightManager.addFlight(cairoAlex);

        assertEquals(List.of(cairoLuxor), flightManager.searchFlights("cai", "LXR"));
        assertEquals(List.of(cairoLuxor), flightManager.searchFlights("Cairo", "Luxor"));
        assertEquals(List.of(cairoLuxor), flightManager.searchFlights("  CAIRO  ", "  luxor  "));
        assertEquals(List.of(cairoAlex), flightManager.searchFlights("CAI", "Alexandria"));
        assertTrue(flightManager.searchFlights(null, "LXR").isEmpty());
        assertTrue(flightManager.searchFlights("CAI", " ").isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> flightManager.searchFlights("CAI", "LXR").clear());
    }

    @Test
    void removesFlightAndExposesImmutable() {
        Flight flight = new DomesticFlight("D1", 100, cairo, luxor, 10);
        flightManager.addFlight(flight);

        assertThrows(UnsupportedOperationException.class, () -> flightManager.getAllFlights().clear());
        assertTrue(flightManager.removeFlight("d1"));
        assertNull(flightManager.findFlight("D1"));
        assertFalse(flightManager.removeFlight("missing"));
        assertFalse(flightManager.removeFlight(" "));
    }

    @Test
    void sortsComparableFlightsByCalculatedPrice() {
        Flight expensive = new DomesticFlight("D2", 200, cairo, luxor, 10);
        Flight cheap = new DomesticFlight("D1", 100, cairo, luxor, 10);
        List<Flight> flights = new ArrayList<>(List.of(expensive, cheap));

        flightManager.sortFlights(flights);

        assertEquals(List.of(cheap, expensive), flights);
        assertThrows(IllegalArgumentException.class, () -> flightManager.sortFlights(null));
        assertThrows(IllegalArgumentException.class, () -> cheap.compareTo(null));
    }

    @Test
    void airportRejectsBlankFieldsAndFormatsForDisplay() {
        assertThrows(IllegalArgumentException.class, () -> new Airport(" ", "Name", "City", "Country"));
        assertThrows(IllegalArgumentException.class, () -> new Airport("AAA", " ", "City", "Country"));
        assertEquals("Cairo International (CAI)", cairo.toString());
    }

    @Test
    void standardizesAirportCodeCityAndCountryBeforeTheyAreUsedInFilters() {
        Airport newYork = new Airport(" jfk ", "JFK Airport", "  nEW   yORK ", "usa");
        Airport losAngeles = new Airport(" lax ", "LAX Airport", "LOS ANGELES", "United States of America");
        Flight route = new DomesticFlight("US101", 100, newYork, losAngeles, 10);
        flightManager.addFlight(route);

        assertEquals("JFK", newYork.getAirportCode());
        assertEquals("New York", newYork.getCity());
        assertEquals("United States", newYork.getCountry());
        assertEquals("Los Angeles", losAngeles.getCity());
        assertEquals("United States", losAngeles.getCountry());
        assertEquals(List.of(route), flightManager.searchFlights("  NEW   YORK ", "los angeles"));
        assertEquals(List.of(route), flightManager.searchFlights("jfk", " LAX "));

        Airline airline = new Airline("US", "Example Air", "uSa");
        assertEquals("United States", airline.getCountry());
    }

    @Test
    void rejectsUnusableCityCountryAndAirportCodeValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("CAI", "Cairo Airport", "a.", "Egypt"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("CAI", "Cairo Airport", "123", "Egypt"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("CAI", "Cairo Airport", "Cairo", "1"));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("CA1", "Cairo Airport", "Cairo", "Egypt"));
    }

    @Test
    void airlineManagerSupportsCrudAndImmutableSnapshots() {
        AirlineManager manager = new AirlineManager();
        Airline airline = new Airline("MS", "EgyptAir", "Egypt");

        manager.addAirline(airline);
        assertSame(airline, manager.findAirline("ms"));
        assertThrows(IllegalArgumentException.class, () -> manager.addAirline(airline));
        assertThrows(IllegalArgumentException.class, () -> manager.addAirline(null));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllAirlines().clear());
        assertTrue(manager.removeAirline("MS"));
        assertFalse(manager.removeAirline("MS"));
        assertNull(manager.findAirline("MS"));
    }
}

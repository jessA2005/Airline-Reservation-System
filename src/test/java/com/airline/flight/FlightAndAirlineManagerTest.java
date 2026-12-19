package com.airline.flight;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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

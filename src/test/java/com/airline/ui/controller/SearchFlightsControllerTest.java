package com.airline.ui.controller;

import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.flight.Flight;
import com.airline.system.AirlineSystem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchFlightsControllerTest {
    private AirlineSystem system;
    private SearchFlightsController controller;
    private Airport cairo;
    private Airport luxor;
    private Flight futureFlight;
    private Flight pastFlight;
    private Flight unscheduledFlight;

    @BeforeEach
    void setUp() {
        AirlineSystem.reset();
        system = AirlineSystem.getInstance();
        controller = new SearchFlightsController(system, null);
        cairo = new Airport("CAI", "Cairo International", "Cairo", "Egypt");
        luxor = new Airport("LXR", "Luxor International", "Luxor", "Egypt");

        LocalDateTime futureDeparture = LocalDateTime.now().plusDays(1);
        futureFlight = new DomesticFlight("FUTURE", 100, cairo, luxor, 10,
                futureDeparture, futureDeparture.plusHours(1));
        system.getFlightManager().addFlight(futureFlight);

        LocalDateTime pastDeparture = LocalDateTime.now().minusHours(2);
        pastFlight = new DomesticFlight("PAST", 100, cairo, luxor, 10,
                futureDeparture, futureDeparture.plusHours(1));
        system.getFlightManager().addFlight(pastFlight);
        pastFlight.setSchedule(pastDeparture, pastDeparture.plusHours(1));

        unscheduledFlight = new DomesticFlight("UNSCHEDULED", 100, cairo, luxor, 10);
        system.getFlightManager().addFlight(unscheduledFlight);
    }

    @Test
    void hidesPastFlightsFromInitialAndFilteredSearchResults() {
        assertEquals(List.of(futureFlight, unscheduledFlight), controller.getAllFlights());
        assertEquals(List.of(futureFlight), controller.filterFlights(cairo, luxor,
                futureFlight.getDepartureTime().toLocalDate()));
        assertEquals(List.of(), controller.filterFlights(cairo, luxor, LocalDate.now().minusDays(1)));
    }

    @Test
    void sortsTheProvidedFlightsByCalculatedPriceWithoutChangingTheInput() {
        Flight expensive = new DomesticFlight("EXPENSIVE", 250, cairo, luxor, 10);
        Flight cheap = new DomesticFlight("CHEAP", 100, cairo, luxor, 10);
        List<Flight> originalOrder = new ArrayList<>(List.of(expensive, cheap));

        List<Flight> sorted = controller.sortFlightsByPrice(originalOrder);

        assertEquals(List.of(cheap, expensive), sorted);
        assertEquals(List.of(expensive, cheap), originalOrder);
        assertThrows(UnsupportedOperationException.class, () -> sorted.clear());
        assertThrows(IllegalArgumentException.class, () -> controller.sortFlightsByPrice(null));
    }

    @Test
    void doesNotOfferCancelledFlightsToPassengers() {
        futureFlight.cancel();

        assertEquals(List.of(unscheduledFlight), controller.getAllFlights());
        assertTrue(controller.filterFlights(cairo, luxor, futureFlight.getDepartureTime().toLocalDate()).isEmpty());
    }
}

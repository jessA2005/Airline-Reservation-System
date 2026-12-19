package com.airline.ui.passenger;

import com.airline.flight.*;
import com.airline.system.*;
import com.airline.ui.controller.SearchFlightsController;
import com.airline.user.*;
import java.time.format.*;
import java.util.*;
import java.util.function.Consumer;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class SearchFlightsView {
    private final Passenger passenger;
    private final SearchFlightsController controller;

    private final VBox flightsList = new VBox(12);
    private final Label countLabel = new Label();
    private List<Flight> displayedFlights = List.of();
    private ComboBox<Airport> fromCombo;
    private ComboBox<Airport> toCombo;
    private DatePicker datePicker;

    public SearchFlightsView(Passenger passenger, AirlineSystem system, Consumer<Flight> onSelectSeat) {
        this.passenger = passenger;
        this.controller = new SearchFlightsController(system, onSelectSeat);
    }

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        VBox headerBox = new VBox(4);
        Label titleLabel = new Label("Hello, " + passenger.getName() + "!");
        titleLabel.getStyleClass().add("hello-title");
        Label subtitleLabel = new Label("Find and book your next flight.");
        subtitleLabel.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(titleLabel, subtitleLabel);

        HBox searchCard = new HBox(14);
        searchCard.getStyleClass().add("search-card");
        searchCard.setAlignment(Pos.BOTTOM_LEFT);

        fromCombo = new ComboBox<>();
        fromCombo.setPromptText("Any origin");
        fromCombo.getStyleClass().add("search-input");
        fromCombo.setMaxWidth(Double.MAX_VALUE);
        fromCombo.setConverter(airportConverter());

        toCombo = new ComboBox<>();
        toCombo.setPromptText("Any destination");
        toCombo.getStyleClass().add("search-input");
        toCombo.setMaxWidth(Double.MAX_VALUE);
        toCombo.setConverter(airportConverter());

        datePicker = new DatePicker();
        datePicker.setPromptText("Any date");
        datePicker.getStyleClass().add("search-input");
        datePicker.setMaxWidth(Double.MAX_VALUE);

        searchCard.getChildren().addAll(
                createField("From", fromCombo),
                createField("To", toCombo),
                createField("Departure date", datePicker));

        Button searchButton = new Button("Search flights");
        searchButton.getStyleClass().add("btn-primary");
        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("btn-secondary");
        searchCard.getChildren().addAll(searchButton, clearButton);

        HBox listHeader = new HBox();
        listHeader.setAlignment(Pos.CENTER_LEFT);
        Label availableLabel = new Label("Available flights");
        availableLabel.getStyleClass().add("section-title");
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        countLabel.getStyleClass().add("section-count");
        Button sortByPriceButton = new Button("Price: Low to High");
        sortByPriceButton.getStyleClass().add("btn-secondary");
        sortByPriceButton.setOnAction(event -> updateFlights(
                controller.sortFlightsByPrice(displayedFlights)));
        listHeader.getChildren().addAll(availableLabel, headerSpacer, sortByPriceButton, countLabel);

        flightsList.setPadding(new Insets(4, 4, 12, 4));
        ScrollPane scrollPane = new ScrollPane(flightsList);
        scrollPane.getStyleClass().add("flight-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        List<Airport> airports = controller.getAvailableAirports();
        fromCombo.getItems().setAll(airports);
        toCombo.getItems().setAll(airports);

        searchButton.setOnAction(event -> updateFlights(
                controller.filterFlights(fromCombo.getValue(), toCombo.getValue(), datePicker.getValue())));
        clearButton.setOnAction(event -> {
            fromCombo.setValue(null);
            toCombo.setValue(null);
            datePicker.setValue(null);
            updateFlights(controller.getAllFlights());
        });
        updateFlights(controller.getAllFlights());

        contentPanel.getChildren().addAll(headerBox, searchCard, listHeader, scrollPane);
        return contentPanel;
    }

    private VBox createField(String labelText, Control control) {
        VBox box = new VBox(6);
        box.setPrefWidth(180);
        HBox.setHgrow(box, Priority.ALWAYS);
        Label label = new Label(labelText);
        label.getStyleClass().add("search-label");
        box.getChildren().addAll(label, control);
        return box;
    }

    private StringConverter<Airport> airportConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(Airport airport) {
                if (airport == null) {
                    return "";
                }
                return airport.getCity() + ", " + airport.getCountry()
                        + " (" + airport.getAirportCode() + ")";
            }

            @Override
            public Airport fromString(String value) {
                return null;
            }
        };
    }

    private void renderFlights(List<Flight> flights) {
        flightsList.getChildren().clear();
        countLabel.setText(flights.size() + (flights.size() == 1 ? " flight found" : " flights found"));
        if (flights.isEmpty()) {
            Label emptyLabel = new Label("No flights match your search.");
            emptyLabel.getStyleClass().add("page-subtitle");
            flightsList.getChildren().add(emptyLabel);
            return;
        }
        flights.forEach(flight -> flightsList.getChildren().add(createFlightCard(flight)));
    }

    private void updateFlights(List<Flight> flights) {
        displayedFlights = List.copyOf(flights);
        renderFlights(displayedFlights);
    }

    private HBox createFlightCard(Flight flight) {
        HBox card = new HBox(18);
        card.getStyleClass().add("flight-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox flightBox = new VBox(2);
        flightBox.setPrefWidth(110);
        Label flightId = new Label(flight.getFlightId());
        flightId.getStyleClass().add("flight-main-text");
        Label flightType = new Label(flight instanceof DomesticFlight ? "Domestic" : "International");
        flightType.getStyleClass().add("flight-sub-text");
        flightBox.getChildren().addAll(flightId, flightType);

        VBox routeBox = new VBox(2);
        routeBox.setPrefWidth(180);
        Label route = new Label(flight.getOrigin().getAirportCode() + " → "
                + flight.getDestination().getAirportCode());
        route.getStyleClass().add("flight-main-text");
        Label cities = new Label(flight.getOrigin().getCity() + " to " + flight.getDestination().getCity());
        cities.getStyleClass().add("flight-sub-text");
        routeBox.getChildren().addAll(route, cities);

        Label departure = new Label(formatDeparture(flight));
        departure.getStyleClass().add("flight-meta");
        departure.setPrefWidth(150);

        int availableSeats = controller.getAvailableSeatCount(flight);
        Label seats = new Label(availableSeats + " seats left");
        seats.getStyleClass().add("flight-sub-text");
        seats.setPrefWidth(95);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label price = new Label(String.format(Locale.US, "$%.2f", flight.calculatePrice()));
        price.getStyleClass().add("flight-price");

        Button selectSeat = new Button("Select seat");
        selectSeat.getStyleClass().add("btn-select-seat");
        selectSeat.setDisable(availableSeats == 0);
        selectSeat.setOnAction(event -> controller.onSelectSeatClicked(flight));

        card.getChildren().addAll(flightBox, routeBox, departure, seats, spacer, price, selectSeat);
        return card;
    }

    private String formatDeparture(Flight flight) {
        if (flight.getDepartureTime() == null) {
            return "Schedule unavailable";
        }
        return flight.getDepartureTime().format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"));
    }
}

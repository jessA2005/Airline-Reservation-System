package com.airline.ui.passenger;

import com.airline.booking.Seat;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.flight.Flight;
import com.airline.system.AirlineSystem;
import com.airline.user.Passenger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class SearchFlightsView {
    private final Passenger passenger;
    private final Runnable onBookingCreated;
    private final AirlineSystem system = AirlineSystem.getInstance();
    private final VBox flightsList = new VBox(12);
    private final Label countLabel = new Label();
    private ComboBox<Airport> fromCombo;
    private ComboBox<Airport> toCombo;
    private DatePicker datePicker;

    public SearchFlightsView(Passenger passenger, Runnable onBookingCreated) {
        this.passenger = passenger;
        this.onBookingCreated = onBookingCreated;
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

        toCombo = new ComboBox<>();
        toCombo.setPromptText("Any destination");
        toCombo.getStyleClass().add("search-input");
        toCombo.setMaxWidth(Double.MAX_VALUE);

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
        listHeader.getChildren().addAll(availableLabel, headerSpacer, countLabel);

        flightsList.setPadding(new Insets(4, 4, 12, 4));
        ScrollPane scrollPane = new ScrollPane(flightsList);
        scrollPane.getStyleClass().add("flight-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        loadAirports();
        searchButton.setOnAction(event -> renderFlights(getFilteredFlights()));
        clearButton.setOnAction(event -> {
            fromCombo.setValue(null);
            toCombo.setValue(null);
            datePicker.setValue(null);
            renderFlights(system.getFlightManager().getAllFlights());
        });
        renderFlights(system.getFlightManager().getAllFlights());

        contentPanel.getChildren().addAll(headerBox, searchCard, listHeader, scrollPane);
        return contentPanel;
    }

    private VBox createField(String labelText, javafx.scene.control.Control control) {
        VBox box = new VBox(6);
        box.setPrefWidth(180);
        HBox.setHgrow(box, Priority.ALWAYS);
        Label label = new Label(labelText);
        label.getStyleClass().add("search-label");
        box.getChildren().addAll(label, control);
        return box;
    }

    private void loadAirports() {
        List<Airport> airports = new ArrayList<>();
        for (Flight flight : system.getFlightManager().getAllFlights()) {
            addAirportIfMissing(airports, flight.getOrigin());
            addAirportIfMissing(airports, flight.getDestination());
        }
        fromCombo.getItems().setAll(airports);
        toCombo.getItems().setAll(airports);
    }

    private void addAirportIfMissing(List<Airport> airports, Airport candidate) {
        boolean exists = airports.stream().anyMatch(airport ->
                airport.getAirportCode().equalsIgnoreCase(candidate.getAirportCode()));
        if (!exists) {
            airports.add(candidate);
        }
    }

    private List<Flight> getFilteredFlights() {
        Airport from = fromCombo.getValue();
        Airport to = toCombo.getValue();
        LocalDate date = datePicker.getValue();
        return system.getFlightManager().getAllFlights().stream()
                .filter(flight -> from == null || flight.getOrigin().getAirportCode()
                        .equalsIgnoreCase(from.getAirportCode()))
                .filter(flight -> to == null || flight.getDestination().getAirportCode()
                        .equalsIgnoreCase(to.getAirportCode()))
                .filter(flight -> date == null || (flight.getDepartureTime() != null
                        && flight.getDepartureTime().toLocalDate().equals(date)))
                .toList();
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

        int availableSeats = system.getSeatManager().getAvailableSeats(flight).size();
        Label seats = new Label(availableSeats + " seats left");
        seats.getStyleClass().add("flight-sub-text");
        seats.setPrefWidth(95);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label price = new Label(String.format(java.util.Locale.US, "$%.2f", flight.calculatePrice()));
        price.getStyleClass().add("flight-price");

        Button selectSeat = new Button("Select seat");
        selectSeat.getStyleClass().add("btn-select-seat");
        selectSeat.setDisable(availableSeats == 0);
        selectSeat.setOnAction(event -> createBooking(flight));

        card.getChildren().addAll(flightBox, routeBox, departure, seats, spacer, price, selectSeat);
        return card;
    }

    private String formatDeparture(Flight flight) {
        if (flight.getDepartureTime() == null) {
            return "Schedule unavailable";
        }
        return flight.getDepartureTime().format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm"));
    }

    private void createBooking(Flight flight) {
        List<Seat> availableSeats = system.getSeatManager().getAvailableSeats(flight);
        if (availableSeats.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "No seats remain on this flight.").showAndWait();
            renderFlights(getFilteredFlights());
            return;
        }
        ChoiceDialog<Seat> seatDialog = new ChoiceDialog<>(availableSeats.get(0), availableSeats);
        seatDialog.setTitle("Choose a seat");
        seatDialog.setHeaderText("Select an available seat on " + flight.getFlightId());
        seatDialog.setContentText("Seat:");
        seatDialog.showAndWait().ifPresent(seat -> {
            try {
                var booking = system.bookSeat(passenger, flight, seat.getSeatNumber());
                new Alert(Alert.AlertType.INFORMATION, "Seat reserved. Booking " + booking.getBookingId()
                        + " is pending payment. Open My bookings to pay and receive your ticket.").showAndWait();
                onBookingCreated.run();
            } catch (Exception exception) {
                new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait();
            }
        });
    }
}

package com.airline.ui.util.Admin;

import com.airline.booking.Booking;
import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.payment.Payment;
import com.airline.user.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class AdminOverview {
    private static final DateTimeFormatter DEPARTURE_FMT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm");

    public VBox getContentView() {
        Label title = new Label("Admin Overview");
        title.getStyleClass().add("content-title");
        Label description = new Label("Current System Status and Overview.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        HBox statsBox = new HBox(14,
                statCard("Total Flights", String.valueOf(Flight.getFlightCounter()), "Active flights in the system"),
                statCard("Total Users", String.valueOf(User.getUserCount()), "Registered users"),
                statCard("Total Bookings", String.valueOf(Booking.getBookingCounter()), "Completed bookings"),
                statCard("Revenue", String.valueOf(Payment.getTotalRevenue()), null)
        );

        Label tableTitle = new Label("Departure Table");
        tableTitle.getStyleClass().add("section-title");

        VBox depatureTable = new VBox(14, tableTitle, getFlightTable());
        depatureTable.getStyleClass().addAll("card", "table-card");

        return new VBox(22, titleBox, statsBox, depatureTable);
    }

    private VBox statCard(String title, String value, String subtitle) {
        Label t = new Label(title);
        t.getStyleClass().add("stat-title");
        Label v = new Label(value);
        v.getStyleClass().add("stat-value");

        VBox card = new VBox(6, t, v);
        if (subtitle != null) {
            Label s = new Label(subtitle);
            s.getStyleClass().add("stat-sub");
            card.getChildren().add(s);
        }
        card.getStyleClass().addAll("card", "stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private TableView<Flight> getFlightTable() {
        TableView<Flight> table = new TableView<>(sampleFlights());
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPrefHeight(46 * table.getItems().size() + 42); 

        TableColumn<Flight, String> flightCol = textColumn("Flight", Flight::getFlightId, 100);
        TableColumn<Flight, String> priceCol = textColumn("Price", f -> String.format("$%,.2f", f.getBasePrice()), 150);
        TableColumn<Flight, String> routeCol = textColumn("Route",
                f -> f.getOrigin().getAirportCode() + "  →  " + f.getDestination().getAirportCode(), 130);
        TableColumn<Flight, String> depCol = textColumn("Departure",
                f -> f.getDepartureTime() == null ? "—" : DEPARTURE_FMT.format(f.getDepartureTime()), 170);

        table.getColumns().addAll(flightCol, priceCol, routeCol, depCol);
        return table;
    }

    private TableColumn<Flight, String> textColumn(String title, Function<Flight, String> getter, double width) {
        TableColumn<Flight, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }

    private static class SampleFlight extends Flight {
        SampleFlight(String id, double price, Airport from, Airport to, LocalDateTime dep, LocalDateTime arr) {
            super(id, price, from, to, dep, arr);
        }

        @Override
        public double calculatePrice() { return basePrice; }

        @Override
        public String displayInfo() { return flightId; }
    }

    private ObservableList<Flight> sampleFlights() {
        return FXCollections.observableArrayList(
            new SampleFlight("FL-101", 145.00, new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt"), new Airport("HRG", "Hurghada International Airport", "Hurghada", "Egypt"), LocalDateTime.of(2026, 12, 15, 8, 30), LocalDateTime.of(2026, 12, 15, 9, 40)),
            new SampleFlight("FL-204", 380.50, new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt"), new Airport("DXB", "Dubai International Airport", "Dubai", "UAE"), LocalDateTime.of(2026, 12, 18, 13, 15), LocalDateTime.of(2026, 12, 18, 18, 45)),
            new SampleFlight("FL-310", 620.00, new Airport("LHR", "Heathrow Airport", "London", "United Kingdom"), new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA"), LocalDateTime.of(2026, 12, 20, 22, 0), LocalDateTime.of(2026, 12, 21, 1, 15)),
            new SampleFlight("FL-412", 95.75, new Airport("HND", "Haneda Airport", "Tokyo", "Japan"), new Airport("ITM", "Itami Airport", "Osaka", "Japan"), LocalDateTime.of(2026, 12, 22, 7, 0), LocalDateTime.of(2026, 12, 22, 8, 10)),
            new SampleFlight("FL-508", 890.00, new Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany"), new Airport("SIN", "Changi Airport", "Singapore", "Singapore"), LocalDateTime.of(2026, 12, 26, 14, 20), LocalDateTime.of(2026, 12, 27, 9, 30)),
            new SampleFlight("FL-619", 745.25, new Airport("LAX", "Los Angeles International Airport", "Los Angeles", "USA"), new Airport("CDG", "Charles de Gaulle Airport", "Paris", "France"), LocalDateTime.of(2026, 12, 29, 16, 40), LocalDateTime.of(2026, 12, 30, 12, 25))
        );
    }
}

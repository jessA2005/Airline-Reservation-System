package com.airline.ui.util.Admin;

import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.payment.Payment;
import com.airline.user.User;

import java.time.LocalDateTime;
import java.util.function.Function;

import com.airline.booking.Booking;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class AdminOverview {
    private Flight flight;

    public VBox setContentView() {
        Label title = new Label("Admin Overview");
        title.getStyleClass().add("content-title");
        Label description = new Label("Current System Status and Overview.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        VBox statsBox = new VBox(14,
                statCard("Total Flights", String.valueOf(Flight.getFlightCounter()), "Active flights in the system"),
                statCard("Total Users", String.valueOf(User.getUserCount()), "Registered users"),
                statCard("Total Bookings", String.valueOf(Booking.getBookingCounter()), "Completed bookings"),
                statCard("Revenue", String.valueOf(Payment.getTotalRevenue()), null)
            );

            Label tableTitle = new Label("Departure Table");
            tableTitle.getStyleClass().add("section-title");

            VBox depatureTable = new VBox(14, tableTitle, getFlightTable());

        return depatureTable;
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
        table.setPrefHeight(46 * table.getItems().size() + 42); // rows + header, no empty rows

        TableColumn<Flight, String> flightCol = textColumn("Flight", flight.getFlightId(), 100);
        TableColumn<Flight, String> airlineCol = textColumn("Price", flight.getBasePrice(), 150);
        TableColumn<Flight, String> routeCol = textColumn("Route", f -> f.from() + "  →  " + f.to(), 130);
        TableColumn<Flight, String> depCol = textColumn("Departure", f -> DEPARTURE_FMT.format(f.departure()), 170);
        TableColumn<Flight, String> typeCol = textColumn("Type", Flight::type, 130);

        TableColumn<Flight, Flight> seatsCol = new TableColumn<>("Seats sold");
        seatsCol.setPrefWidth(220);
        seatsCol.setSortable(false);
        seatsCol.setReorderable(false);
        seatsCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        seatsCol.setCellFactory(col -> new TableCell<>() {
            private final ProgressBar bar = new ProgressBar();
            private final Label count = new Label();
            private final HBox box = new HBox(10, bar, count);

            {
                bar.getStyleClass().add("seat-bar");
                bar.setPrefWidth(120);
                count.getStyleClass().add("seat-count");
                box.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Flight f, boolean empty) {
                super.updateItem(f, empty);
                setText(null);
                if (empty || f == null) {
                    setGraphic(null);
                    return;
                }
                bar.setProgress((double) f.seatsSold() / f.capacity());
                count.setText(f.seatsSold() + " / " + f.capacity());
                setGraphic(box);
            }
        });

        table.getColumns().addAll(flightCol, airlineCol, routeCol, depCol, typeCol, seatsCol);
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

    private ObservableList<Flight> sampleFlights() {
        return FXCollections.observableArrayList(
            new Flight("FL-101", 145.00, new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt"), new Airport("HRG", "Hurghada International Airport", "Hurghada", "Egypt"), LocalDateTime.of(2026, 12, 15, 8, 30), LocalDateTime.of(2026, 12, 15, 9, 40)),
            new Flight("FL-204", 380.50, new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt"), new Airport("DXB", "Dubai International Airport", "Dubai", "UAE"), LocalDateTime.of(2026, 12, 18, 13, 15), LocalDateTime.of(2026, 12, 18, 18, 45)),
            new Flight("FL-310", 620.00, new Airport("LHR", "Heathrow Airport", "London", "United Kingdom"), new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA"), LocalDateTime.of(2026, 12, 20, 22, 0), LocalDateTime.of(2026, 12, 21, 1, 15)),
            new Flight("FL-412", 95.75, new Airport("HND", "Haneda Airport", "Tokyo", "Japan"), new Airport("ITM", "Itami Airport", "Osaka", "Japan"), LocalDateTime.of(2026, 12, 22, 7, 0), LocalDateTime.of(2026, 12, 22, 8, 10)),
            new Flight("FL-508", 890.00, new Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany"), new Airport("SIN", "Changi Airport", "Singapore", "Singapore"), LocalDateTime.of(2026, 12, 26, 14, 20), LocalDateTime.of(2026, 12, 27, 9, 30)),
            new Flight("FL-619", 745.25, new Airport("LAX", "Los Angeles International Airport", "Los Angeles", "USA"), new Airport("CDG", "Charles de Gaulle Airport", "Paris", "France"), LocalDateTime.of(2026, 12, 29, 16, 40), LocalDateTime.of(2026, 12, 30, 12, 25))
        );
    }
}

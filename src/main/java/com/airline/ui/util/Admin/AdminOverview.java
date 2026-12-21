package com.airline.ui.util.Admin;

import com.airline.flight.Flight;
import com.airline.flight.FlightManager;
import com.airline.payment.Payment;
import com.airline.payment.PaymentStatus;
import com.airline.system.AirlineSystem;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class AdminOverview {
    private static final DateTimeFormatter DEPARTURE_FMT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm");

    private final FlightManager manager = AdminController.getFlightManager();

    public VBox getContentView() {
        Label title = new Label("Admin Overview");
        title.getStyleClass().add("content-title");
        Label description = new Label("Current System Status and Overview.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        AirlineSystem system = AirlineSystem.getInstance();
        int totalUsers = system.getUserManager().getAllUsers().size();
        int totalBookings = system.getBookingManager().getAllBookings().size();
        double totalRevenue = system.getPaymentManager().getAllPayments().stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.SUCCESSFUL)
                .mapToDouble(Payment::getAmount)
                .sum();

        HBox statsBox = new HBox(14,
                statCard("Total Flights", String.valueOf(manager.getAllFlights().size()), "Active flights in the system"),
                statCard("Total Users", String.valueOf(totalUsers), "Registered users"),
                statCard("Total Bookings", String.valueOf(totalBookings), "Completed bookings"),
                statCard("Revenue", String.format("$%,.2f", totalRevenue), null)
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
        TableView<Flight> table = new TableView<>(FXCollections.observableArrayList(manager.getAllFlights()));
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No flights yet."));
        table.setFixedCellSize(46);
        table.setPrefHeight(46 * Math.max(1, table.getItems().size()) + 42); // rows + header, no empty rows

        TableColumn<Flight, String> flightCol = textColumn("Flight", Flight::getFlightId, 100);
        TableColumn<Flight, String> priceCol = textColumn("Price", f -> String.format("$%,.2f", f.calculatePrice()), 150);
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
}

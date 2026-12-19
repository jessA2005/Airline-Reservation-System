package com.airline.ui.util.Admin;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.BookingStatus;
import com.airline.flight.Flight;
import com.airline.payment.Payment;
import com.airline.payment.PaymentManager;
import com.airline.ui.controller.AdminController;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class AdminBookings {
    private static final DateTimeFormatter DEPARTURE_FMT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm");
    private static final String ALL = "All statuses";

    private final BookingManager manager = AdminController.getBookingManager();
    private final PaymentManager paymentManager = AdminController.getPaymentManager();
    private final ObservableList<Booking> bookings = FXCollections.observableArrayList(newestFirst());
    private TableView<Booking> table;

    public VBox getContentView() {
        Label title = new Label("Bookings");
        title.getStyleClass().add("content-title");
        Label description = new Label("Every reservation across all flights.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        Label cardTitle = new Label("All bookings");
        cardTitle.getStyleClass().add("section-title");

        ComboBox<String> statusFilter = new ComboBox<>(
                FXCollections.observableArrayList(ALL, "Pending", "Confirmed", "Cancelled"));
        statusFilter.setValue(ALL);
        statusFilter.getStyleClass().add("form-input");
        FilteredList<Booking> filtered = new FilteredList<>(bookings, b -> true);
        statusFilter.valueProperty().addListener((obs, oldValue, value) -> filtered
                .setPredicate(b -> ALL.equals(value) || pretty(b.getStatus()).equals(value)));

        table = getBookingTable(filtered);

        Button viewButton = new Button("View ticket");
        viewButton.getStyleClass().add("secondary-button");
        viewButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        viewButton.setOnAction(e -> showTicket(table.getSelectionModel().getSelectedItem()));

        Button cancelButton = new Button("Cancel booking");
        cancelButton.getStyleClass().add("danger-button");
        cancelButton.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() == BookingStatus.CANCELLED;
        }, table.getSelectionModel().selectedItemProperty()));
        cancelButton.setOnAction(e -> cancelSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(10, cardTitle, statusFilter, spacer, viewButton, cancelButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, cardHeader, table);
        card.getStyleClass().addAll("card", "table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        VBox content = new VBox(22, titleBox, card);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private List<Booking> newestFirst() {
        List<Booking> list = new ArrayList<>(manager.getAllBookings());
        Collections.reverse(list);
        return list;
    }

    private TableView<Booking> getBookingTable(ObservableList<Booking> items) {
        TableView<Booking> table = new TableView<>(items);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No bookings yet."));

        table.getColumns().addAll(
                textColumn("Booking", b -> shortId(b), 90),
                textColumn("Passenger", b -> b.getPassenger().getName(), 110),
                textColumn("Flight", Booking::getFlightId, 70),
                textColumn("Route", b -> b.getFlight().getOrigin().getAirportCode() + "  →  "
                        + b.getFlight().getDestination().getAirportCode(), 100),
                textColumn("Departure", b -> b.getFlight().getDepartureTime() == null ? "—"
                        : DEPARTURE_FMT.format(b.getFlight().getDepartureTime()), 130),
                textColumn("Seat", b -> b.getSeatNumber() + " · " + pretty(b.getSeatClass()), 110),
                textColumn("Total", b -> String.format("$%,.2f", b.getTotalAmount()), 90),
                pillColumn("Booking", b -> pretty(b.getStatus()), 95),
                pillColumn("Payment", this::paymentStatusOf, 95));
        return table;
    }

    private String paymentStatusOf(Booking b) {
        if (b.getPaymentId() == null)
            return "—";
        Payment payment = paymentManager.findPayment(b.getPaymentId());
        return payment == null ? "—" : pretty(payment.getPaymentStatus());
    }

    private void cancelSelected() {
        Booking selected = table.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Cancel booking " + shortId(selected) + "?",
                ButtonType.YES, ButtonType.NO);
        styled(confirm);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES)
            return;

        try {
            manager.cancelBooking(selected.getBookingId());
            table.refresh();
            table.getSelectionModel().clearSelection();
        } catch (Exception ex) {
            Alert error = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            styled(error);
            error.setHeaderText(null);
            error.showAndWait();
        }
    }

    private void showTicket(Booking b) {
        Flight f = b.getFlight();
        String text = "Passenger:   " + b.getPassenger().getName()
                + "\nPassport:    " + b.getPassportNumber()
                + "\nFlight:      " + f.getFlightId()
                + "\nFrom:        " + f.getOrigin().getName() + " (" + f.getOrigin().getAirportCode() + ")"
                + "\nTo:          " + f.getDestination().getName() + " (" + f.getDestination().getAirportCode() + ")"
                + "\nDeparture:   " + (f.getDepartureTime() == null ? "—" : DEPARTURE_FMT.format(f.getDepartureTime()))
                + "\nArrival:     " + (f.getArrivalTime() == null ? "—" : DEPARTURE_FMT.format(f.getArrivalTime()))
                + "\nSeat:        " + b.getSeatNumber() + " · " + pretty(b.getSeatClass())
                + "\nTotal:       " + String.format("$%,.2f", b.getTotalAmount())
                + "\nStatus:      " + pretty(b.getStatus());
        Alert ticket = new Alert(Alert.AlertType.INFORMATION, text);
        styled(ticket);
        ticket.setTitle("Ticket");
        ticket.setHeaderText("Ticket " + shortId(b));
        ticket.showAndWait();
    }

    private void styled(Alert alert) {
        alert.initOwner(table.getScene().getWindow());
        alert.getDialogPane().getStylesheets().addAll(table.getScene().getStylesheets());
    }

    private String shortId(Booking b) {
        return "BK-" + b.getBookingId().substring(0, 6).toUpperCase();
    }

    private String pretty(Enum<?> value) {
        StringBuilder sb = new StringBuilder();
        for (String word : value.name().split("_")) {
            if (sb.length() > 0)
                sb.append(' ');
            sb.append(word.charAt(0)).append(word.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    private TableColumn<Booking, String> textColumn(String title, Function<Booking, String> getter, double width) {
        TableColumn<Booking, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }

    private TableColumn<Booking, String> pillColumn(String title, Function<Booking, String> getter, double width) {
        TableColumn<Booking, String> col = textColumn(title, getter, width);
        col.setCellFactory(c -> new TableCell<>() {
            private final Label pill = new Label();

            {
                pill.getStyleClass().add("pill");
            }

            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) {
                    setText(null);
                    setGraphic(null);
                } else if (text.equals("—")) {
                    setText(text);
                    setGraphic(null);
                } else {
                    setText(null);
                    pill.setText(text);
                    pill.getStyleClass().removeAll("pill-green", "pill-amber", "pill-red", "pill-blue", "pill-gray");
                    pill.getStyleClass().add(pillClass(text));
                    setGraphic(pill);
                }
            }
        });
        return col;
    }

    private String pillClass(String text) {
        switch (text) {
            case "Confirmed":
            case "Successful":
                return "pill-green";
            case "Pending":
                return "pill-amber";
            case "Cancelled":
            case "Failed":
                return "pill-red";
            case "Refunded":
                return "pill-blue";
            default:
                return "pill-gray";
        }
    }
}

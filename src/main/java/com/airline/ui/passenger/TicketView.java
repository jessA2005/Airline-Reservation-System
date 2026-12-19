package com.airline.ui.passenger;

import com.airline.booking.Booking;
import com.airline.flight.Flight;
import com.airline.ticket.Ticket;
import com.airline.ticket.TicketStatus;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class TicketView {

    private static final DateTimeFormatter DEPARTURE_FMT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm");

    private final Booking booking;
    private final Ticket ticket;

    public TicketView(Booking booking, Ticket ticket) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking is required.");
        }
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket is required.");
        }
        this.booking = booking;
        this.ticket = ticket;
    }

    public void showAndWait() {
        Stage stage = new Stage();
        stage.setTitle("Ticket " + ticket.getTicketId());
        stage.setResizable(false);

        VBox root = new VBox();
        root.getStyleClass().add("payment-shell");

        root.getChildren().addAll(buildHeader(), buildBody(stage));

        Scene scene = new Scene(root, 480, 560);
        scene.getStylesheets().add(getClass().getResource("/com/airline/ui/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.showAndWait();
    }

    private VBox buildHeader() {
        Label title = new Label("Boarding pass");
        title.getStyleClass().add("payment-header-title");

        Label subtitle = new Label(ticket.getTicketId());
        subtitle.getStyleClass().add("payment-header-subtitle");

        VBox left = new VBox(4, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus().toString());
        statusBadge.getStyleClass().add(
                ticket.getStatus() == TicketStatus.VALID ? "badge-confirmed" : "badge-cancelled");

        HBox row = new HBox(16, left, spacer, statusBadge);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(row);
        header.getStyleClass().add("payment-header");
        return header;
    }

    private VBox buildBody(Stage stage) {
        Flight flight = booking.getFlight();

        VBox body = new VBox(16);
        body.getStyleClass().add("payment-body");
        body.setPadding(new Insets(22, 24, 24, 24));
        VBox.setVgrow(body, Priority.ALWAYS);
        
        VBox originBox = new VBox(2,
                styledLabel(flight.getOrigin().getAirportCode(), "hello-title"),
                styledLabel(flight.getOrigin().getCity(), "flight-sub-text"));
        originBox.setAlignment(Pos.CENTER_LEFT);

        Label arrow = styledLabel("→", "hello-title");

        VBox destBox = new VBox(2,
                styledLabel(flight.getDestination().getAirportCode(), "hello-title"),
                styledLabel(flight.getDestination().getCity(), "flight-sub-text"));
        destBox.setAlignment(Pos.CENTER_RIGHT);

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox routeBanner = new HBox(10, originBox, leftSpacer, arrow, rightSpacer, destBox);
        routeBanner.getStyleClass().add("payment-summary-card");
        routeBanner.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(16);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        String shortBookingId = "BK-" + booking.getBookingId()
                .substring(0, Math.min(8, booking.getBookingId().length())).toUpperCase(Locale.ROOT);
        String departure = flight.getDepartureTime() == null
                ? "Schedule unavailable"
                : DEPARTURE_FMT.format(flight.getDepartureTime());

        grid.add(detailItem("Passenger", booking.getPassenger().getName()), 0, 0);
        grid.add(detailItem("Passport", booking.getPassportNumber()), 1, 0);
        grid.add(detailItem("Flight", flight.getFlightId()), 0, 1);
        grid.add(detailItem("Seat", booking.getSeat().getSeatNumber() + " · " + booking.getSeatClass()), 1, 1);
        grid.add(detailItem("Departure", departure), 0, 2);
        grid.add(detailItem("Total paid", String.format(Locale.US, "$%.2f", booking.getTotalAmount())), 1, 2);
        grid.add(detailItem("Booking ID", shortBookingId), 0, 3);
        grid.add(detailItem("Ticket status", ticket.getStatus().toString()), 1, 3);

        VBox detailsCard = new VBox(grid);
        detailsCard.getStyleClass().add("profile-card");
        detailsCard.setPadding(new Insets(20, 22, 20, 22));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("Close");
        closeButton.getStyleClass().add("btn-primary");
        closeButton.setDefaultButton(true);
        closeButton.setMaxWidth(Double.MAX_VALUE);
        closeButton.setOnAction(e -> stage.close());

        body.getChildren().addAll(routeBanner, detailsCard, spacer, closeButton);
        return body;
    }

    private VBox detailItem(String labelText, String valueText) {
        Label label = styledLabel(labelText, "detail-label");
        Label value = styledLabel(valueText, "detail-value");
        value.setWrapText(true);
        return new VBox(3, label, value);
    }

    private Label styledLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }
}

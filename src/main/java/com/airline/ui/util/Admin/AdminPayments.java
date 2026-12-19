package com.airline.ui.util.Admin;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.payment.CreditCardPayment;
import com.airline.payment.DigitalWalletPayment;
import com.airline.payment.Payment;
import com.airline.payment.PaymentManager;
import com.airline.payment.PaymentMethod;
import com.airline.payment.PaymentStatus;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class AdminPayments {
    private final PaymentManager manager = AdminController.getPaymentManager();
    private final BookingManager bookingManager = AdminController.getBookingManager();

    public VBox getContentView() {
        Label title = new Label("Payments");
        title.getStyleClass().add("content-title");
        Label description = new Label("Card and wallet transactions, including refunds.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        List<Payment> payments = new ArrayList<>(manager.getAllPayments());
        Collections.reverse(payments); // newest first

        double collected = 0;
        double refunded = 0;
        int failed = 0;
        for (Payment p : payments) {
            if (p.getPaymentStatus() == PaymentStatus.SUCCESSFUL) collected += p.getAmount();
            if (p.getPaymentStatus() == PaymentStatus.REFUNDED) refunded += p.getAmount();
            if (p.getPaymentStatus() == PaymentStatus.FAILED) failed++;
        }

        HBox statsBox = new HBox(18,
                statCard("COLLECTED", money(collected)),
                statCard("REFUNDED", money(refunded)),
                statCard("FAILED PAYMENTS", String.valueOf(failed)));

        Label tableTitle = new Label("Transactions");
        tableTitle.getStyleClass().add("section-title");

        TableView<Payment> table = getPaymentTable(payments);

        VBox card = new VBox(14, tableTitle, table);
        card.getStyleClass().addAll("card", "table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        VBox content = new VBox(22, titleBox, statsBox, card);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private VBox statCard(String title, String value) {
        Label t = new Label(title);
        t.getStyleClass().add("stat-title");
        Label v = new Label(value);
        v.getStyleClass().add("stat-value");

        VBox card = new VBox(6, t, v);
        card.getStyleClass().addAll("card", "stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private TableView<Payment> getPaymentTable(List<Payment> payments) {
        TableView<Payment> table = new TableView<>(FXCollections.observableArrayList(payments));
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No payments yet."));

        table.getColumns().addAll(
                textColumn("Payment", Payment::getPaymentId, 90),
                textColumn("Booking", p -> {
                    Booking b = bookingFor(p);
                    return b == null ? "—" : "BK-" + b.getBookingId().substring(0, 6).toUpperCase();
                }, 90),
                textColumn("Passenger", p -> {
                    Booking b = bookingFor(p);
                    return b == null ? "—" : b.getPassenger().getName();
                }, 130),
                textColumn("Amount", p -> money(p.getAmount()), 100),
                textColumn("Method", this::methodOf, 220),
                pillColumn("Status", p -> pretty(p.getPaymentStatus()), 110));
        return table;
    }

    // A payment doesn't know its booking, but the booking remembers its payment ID
    private Booking bookingFor(Payment payment) {
        for (Booking b : bookingManager.getAllBookings()) {
            if (payment.getPaymentId().equals(b.getPaymentId())) return b;
        }
        return null;
    }

    private String methodOf(Payment payment) {
        PaymentMethod method = payment.getPaymentMethod();
        if (method instanceof CreditCardPayment) {
            String masked = ((CreditCardPayment) method).getMaskedCardNumber();
            return "Credit card •••• " + masked.substring(masked.length() - 4);
        }
        if (method instanceof DigitalWalletPayment) {
            DigitalWalletPayment wallet = (DigitalWalletPayment) method;
            return wallet.getWalletProvider() + " (" + wallet.getMaskedWalletAccount() + ")";
        }
        return "Not selected";
    }

    private String money(double value) {
        return String.format("$%,.2f", value);
    }

    private String pretty(Enum<?> value) {
        String name = value.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    private TableColumn<Payment, String> textColumn(String title, Function<Payment, String> getter, double width) {
        TableColumn<Payment, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }

    private TableColumn<Payment, String> pillColumn(String title, Function<Payment, String> getter, double width) {
        TableColumn<Payment, String> col = textColumn(title, getter, width);
        col.setCellFactory(c -> new TableCell<>() {
            private final Label pill = new Label();

            {
                pill.getStyleClass().add("pill");
            }

            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                setText(null);
                if (empty || text == null) {
                    setGraphic(null);
                    return;
                }
                pill.setText(text);
                pill.getStyleClass().removeAll("pill-green", "pill-amber", "pill-red", "pill-blue", "pill-gray");
                pill.getStyleClass().add(pillClass(text));
                setGraphic(pill);
            }
        });
        return col;
    }

    private String pillClass(String text) {
        switch (text) {
            case "Successful": return "pill-green";
            case "Pending":    return "pill-amber";
            case "Failed":     return "pill-red";
            case "Refunded":   return "pill-blue";
            default:           return "pill-gray";
        }
    }
}

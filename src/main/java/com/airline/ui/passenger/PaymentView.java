package com.airline.ui.passenger;

import com.airline.booking.Booking;
import com.airline.payment.CreditCardPayment;
import com.airline.payment.DigitalWalletPayment;
import com.airline.payment.PaymentMethod;
import com.airline.system.AirlineSystem;
import com.airline.ticket.Ticket;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PaymentView {

    private final Booking booking;
    private final AirlineSystem system;
    private boolean paid = false;

    public PaymentView(Booking booking, AirlineSystem system) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking is required.");
        }
        if (system == null) {
            throw new IllegalArgumentException("AirlineSystem is required.");
        }
        this.booking = booking;
        this.system = system;
    }

    public boolean showAndWait() {
        Stage stage = new Stage();
        stage.setTitle("Complete Payment");
        stage.setResizable(false);

        VBox root = new VBox();
        root.getStyleClass().add("payment-shell");

        root.getChildren().setAll(buildHeader("Complete payment", "Choose a simulated payment method."),
                buildPaymentForm(stage, root));

        Scene scene = new Scene(root, 480, 600);
        scene.getStylesheets().add(getClass().getResource("../css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.showAndWait();
        return paid;
    }

    private VBox buildHeader(String titleText, String subtitleText) {
        Label title = new Label(titleText);
        title.getStyleClass().add("payment-header-title");

        Label subtitle = new Label(subtitleText);
        subtitle.getStyleClass().add("payment-header-subtitle");

        VBox left = new VBox(4, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amountLabel = new Label("TOTAL DUE");
        amountLabel.getStyleClass().add("payment-amount-label");
        Label amountValue = new Label(String.format(Locale.US, "$%.2f", booking.getTotalAmount()));
        amountValue.getStyleClass().add("payment-amount-value");
        VBox right = new VBox(2, amountLabel, amountValue);
        right.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(16, left, spacer, right);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(row);
        header.getStyleClass().add("payment-header");
        return header;
    }

    private VBox buildPaymentForm(Stage stage, VBox root) {
        VBox body = new VBox(16);
        body.getStyleClass().add("payment-body");
        body.setPadding(new Insets(22, 24, 24, 24));
        VBox.setVgrow(body, Priority.ALWAYS);

        String shortId = "BK-" + booking.getBookingId().substring(0, Math.min(8, booking.getBookingId().length()));
        String route = booking.getFlight().getOrigin().getAirportCode()
                + " → " + booking.getFlight().getDestination().getAirportCode();

        HBox summaryCard = new HBox(18,
                summaryItem("Booking", shortId),
                summaryItem("Flight", booking.getFlight().getFlightId()),
                summaryItem("Route", route),
                summaryItem("Seat", booking.getSeat().getSeatNumber()));
        summaryCard.getStyleClass().add("payment-summary-card");
        summaryCard.setAlignment(Pos.CENTER_LEFT);
        summaryCard.setMinHeight(Region.USE_PREF_SIZE);

        Label methodLabel = new Label("Payment method");
        methodLabel.getStyleClass().add("field-label");

        ToggleGroup methodGroup = new ToggleGroup();
        ToggleButton cardBtn = new ToggleButton("Credit card (demo)");
        cardBtn.setToggleGroup(methodGroup);
        cardBtn.setSelected(true);
        cardBtn.getStyleClass().add("segment-btn");

        ToggleButton walletBtn = new ToggleButton("Digital wallet (demo)");
        walletBtn.setToggleGroup(methodGroup);
        walletBtn.getStyleClass().add("segment-btn");

        HBox toggleBox = new HBox(4, cardBtn, walletBtn);
        toggleBox.getStyleClass().add("segment-box");
        toggleBox.setMaxWidth(Region.USE_PREF_SIZE);

        VBox methodSection = new VBox(6, methodLabel, toggleBox);

        TextField cardholderField = new TextField();
        cardholderField.setPromptText("Enter cardholder name");
        cardholderField.getStyleClass().add("input-field");

        TextField cardNumberField = new TextField();
        cardNumberField.setPromptText("At least 16 digits");
        cardNumberField.getStyleClass().add("input-field");

        VBox cardFields = new VBox(12,
                fieldBox("Cardholder name", cardholderField),
                fieldBox("Card number", cardNumberField));

        TextField providerField = new TextField();
        providerField.setPromptText("Enter a wallet provider");
        providerField.getStyleClass().add("input-field");

        TextField accountField = new TextField();
        accountField.setPromptText("Enter a demo wallet account");
        accountField.getStyleClass().add("input-field");

        VBox walletFields = new VBox(12,
                fieldBox("Wallet provider", providerField),
                fieldBox("Wallet account", accountField));
        walletFields.setVisible(false);
        walletFields.setManaged(false);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.setMinHeight(34);
        errorLabel.setPrefHeight(34);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setAlignment(Pos.TOP_LEFT);
        errorLabel.setVisible(false);

        methodGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                oldVal.setSelected(true);
                return;
            }
            boolean isCard = newVal == cardBtn;
            cardFields.setVisible(isCard);
            cardFields.setManaged(isCard);
            walletFields.setVisible(!isCard);
            walletFields.setManaged(!isCard);
            clearError(errorLabel);
        });

        VBox formCard = new VBox(14, methodSection, cardFields, walletFields, errorLabel);
        formCard.getStyleClass().add("profile-card");
        formCard.setPadding(new Insets(18, 20, 18, 20));
        formCard.setMinHeight(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("btn-secondary");
        cancelButton.setOnAction(e -> stage.close());

        Button payButton = new Button(String.format(Locale.US, "Pay $%.2f", booking.getTotalAmount()));
        payButton.getStyleClass().add("btn-primary");
        payButton.setDefaultButton(true);
        payButton.setOnAction(e -> {
            clearError(errorLabel);
            boolean isCard = cardBtn.isSelected();
            PaymentMethod method;
            try {
                if (isCard) {
                    String cardholder = cardholderField.getText().trim();
                    String cardNumber = cardNumberField.getText().trim();
                    if (cardholder.isEmpty()) {
                        showError(errorLabel, "Please enter the cardholder name.");
                        return;
                    }
                    if (cardNumber.isEmpty()) {
                        showError(errorLabel, "Please enter a demo card number (at least 16 digits).");
                        return;
                    }
                    method = new CreditCardPayment(cardNumber, cardholder);
                } else {
                    String provider = providerField.getText().trim();
                    String account = accountField.getText().trim();
                    if (provider.isEmpty()) {
                        showError(errorLabel, "Please enter a wallet provider.");
                        return;
                    }
                    if (account.isEmpty()) {
                        showError(errorLabel, "Please enter a demo wallet account.");
                        return;
                    }
                    method = new DigitalWalletPayment(provider, account);
                }

                Ticket ticket = system.payAndConfirm(booking.getBookingId(), method);
                paid = true;
                root.getChildren().setAll(
                        buildHeader("Payment confirmed", "Your booking is confirmed and ready."),
                        buildSuccessBody(stage, ticket));
            } catch (Exception exception) {
                String msg = exception.getMessage() == null
                        ? "Payment failed. Please check your details and try again."
                        : exception.getMessage();
                showError(errorLabel, msg);
            }
        });

        HBox actionsSpacer = new HBox();
        HBox.setHgrow(actionsSpacer, Priority.ALWAYS);
        HBox actions = new HBox(10, actionsSpacer, cancelButton, payButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        body.getChildren().addAll(summaryCard, formCard, spacer, actions);
        return body;
    }

    private VBox buildSuccessBody(Stage stage, Ticket ticket) {
        VBox body = new VBox(18);
        body.getStyleClass().add("payment-body");
        body.setPadding(new Insets(28, 24, 24, 24));
        VBox.setVgrow(body, Priority.ALWAYS);

        Label checkBadge = new Label("✓ Payment successful");
        checkBadge.getStyleClass().add("badge-confirmed");

        Label ticketTitle = new Label("Ticket " + ticket.getTicketId());
        ticketTitle.getStyleClass().add("section-title");
        ticketTitle.setWrapText(true);

        VBox details = new VBox(10,
                detailRow("Flight", booking.getFlight().getFlightId()),
                detailRow("Route", booking.getFlight().getOrigin().getCity()
                        + " to " + booking.getFlight().getDestination().getCity()),
                detailRow("Seat", booking.getSeat().toString()),
                detailRow("Status", ticket.getStatus().toString()));
        details.getStyleClass().add("payment-summary-card");

        VBox card = new VBox(14, checkBadge, ticketTitle, details);
        card.getStyleClass().add("profile-card");
        card.setPadding(new Insets(22, 22, 22, 22));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button doneButton = new Button("Done");
        doneButton.getStyleClass().add("btn-primary");
        doneButton.setDefaultButton(true);
        doneButton.setMaxWidth(Double.MAX_VALUE);
        doneButton.setOnAction(e -> stage.close());

        body.getChildren().addAll(card, spacer, doneButton);
        return body;
    }

    private VBox summaryItem(String labelText, String valueText) {
        Label label = new Label(labelText);
        label.getStyleClass().add("detail-label");
        Label value = new Label(valueText);
        value.getStyleClass().add("detail-value");
        VBox box = new VBox(2, label, value);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private HBox detailRow(String labelText, String valueText) {
        Label label = new Label(labelText);
        label.getStyleClass().add("detail-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label value = new Label(valueText);
        value.getStyleClass().add("detail-value");
        HBox row = new HBox(10, label, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox fieldBox(String labelText, Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        return new VBox(5, label, input);
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setVisible(true);
    }

    private void clearError(Label label) {
        label.setText("");
        label.setVisible(false);
    }
}

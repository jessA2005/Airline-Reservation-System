package com.airline.ui.passenger;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;


public class SearchFlightsView {

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        VBox headerBox = new VBox(4);
        Label titleLabel = new Label("Hello, Traveler!");
        titleLabel.getStyleClass().add("hello-title");

        Label subtitleLabel = new Label("Find and book your next flight.");
        subtitleLabel.getStyleClass().add("page-subtitle");

        headerBox.getChildren().addAll(titleLabel, subtitleLabel);

        HBox searchCard = new HBox(14);
        searchCard.getStyleClass().add("search-card");
        searchCard.setAlignment(Pos.BOTTOM_LEFT);

        VBox fromBox = new VBox(6);
        fromBox.setPrefWidth(180);
        Label fromLabel = new Label("From");
        fromLabel.getStyleClass().add("search-label");
        ComboBox<String> fromCombo = new ComboBox<>();
        fromCombo.setPromptText("Any origin");
        fromCombo.getStyleClass().add("search-input");
        fromCombo.setMaxWidth(Double.MAX_VALUE);
        fromBox.getChildren().addAll(fromLabel, fromCombo);
        HBox.setHgrow(fromBox, Priority.ALWAYS);

        VBox toBox = new VBox(6);
        toBox.setPrefWidth(180);

        Label toLabel = new Label("To");
        toLabel.getStyleClass().add("search-label");

        ComboBox<String> toCombo = new ComboBox<>();
        toCombo.setPromptText("Any destination");
        toCombo.getStyleClass().add("search-input");
        toCombo.setMaxWidth(Double.MAX_VALUE);

        toBox.getChildren().addAll(toLabel, toCombo);
        HBox.setHgrow(toBox, Priority.ALWAYS);

        VBox dateBox = new VBox(6);
        dateBox.setPrefWidth(180);

        Label dateLabel = new Label("Departure date");
        dateLabel.getStyleClass().add("search-label");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Any date");
        datePicker.getStyleClass().add("search-input");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        
        dateBox.getChildren().addAll(dateLabel, datePicker);
        HBox.setHgrow(dateBox, Priority.ALWAYS);

        Button btnSearchFlights = new Button("Search flights");
        btnSearchFlights.getStyleClass().add("btn-primary");

        Button btnClear = new Button("Clear");
        btnClear.getStyleClass().add("btn-secondary");

        searchCard.getChildren().addAll(fromBox, toBox, dateBox, btnSearchFlights, btnClear);

        HBox listHeader = new HBox();
        listHeader.setAlignment(Pos.CENTER_LEFT);

        Label availableLabel = new Label("Available flights");
        availableLabel.getStyleClass().add("section-title");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label countLabel = new Label("4 flights found");
        countLabel.getStyleClass().add("section-count");

        listHeader.getChildren().addAll(availableLabel, headerSpacer, countLabel);

        VBox flightsList = new VBox(12);
        flightsList.setPadding(new Insets(4, 4, 12, 4));

        flightsList.getChildren().addAll(
            createFlightCard("NA101", "Nile Air", "CAI -> HRG", "Cairo to Hurghada", "Wed 9 Dec, 08:30", "107 seats left", "$97.00"),
            createFlightCard("NA102", "Nile Air", "HRG -> CAI", "Hurghada to Cairo", "Mon 14 Dec, 20:15", "108 seats left", "$92.00"),
            createFlightCard("NA310", "Nile Air", "CAI -> LXR", "Cairo to Luxor", "Sat 12 Dec, 07:45", "108 seats left", "$85.00"),
            createFlightCard("GS402", "Gulf Skies", "CAI -> DXB", "Cairo to Dubai", "Thu 10 Dec, 14:20", "107 seats left", "$365.00")
        );

        ScrollPane scrollPane = new ScrollPane(flightsList);
        scrollPane.getStyleClass().add("flight-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        contentPanel.getChildren().addAll(headerBox, searchCard, listHeader, scrollPane);

        return contentPanel;
    }

    private HBox createFlightCard(String flightNo, String airline, String route, String cities,
                              String departure, String seats, String price) {
    HBox card = new HBox(20);
    card.getStyleClass().add("flight-card");
    card.setAlignment(Pos.CENTER_LEFT);

    VBox flightBox = new VBox(2);
    flightBox.setPrefWidth(100);
    Label lblFlight = new Label(flightNo);
    lblFlight.getStyleClass().add("flight-main-text");
    Label lblAirline = new Label(airline);
    lblAirline.getStyleClass().add("flight-sub-text");
    flightBox.getChildren().addAll(lblFlight, lblAirline);

    VBox routeBox = new VBox(2);
    routeBox.setPrefWidth(160);
    Label lblRoute = new Label(route);
    lblRoute.getStyleClass().add("flight-main-text");
    Label lblCities = new Label(cities);
    lblCities.getStyleClass().add("flight-sub-text");
    routeBox.getChildren().addAll(lblRoute, lblCities);

    Label lblDeparture = new Label(departure);
    lblDeparture.getStyleClass().add("flight-meta");
    lblDeparture.setPrefWidth(150);

    Label lblSeats = new Label(seats);
    lblSeats.getStyleClass().add("flight-sub-text");
    lblSeats.setPrefWidth(100);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    Label lblPrice = new Label(price);
    lblPrice.getStyleClass().add("flight-price");

    Button btnSelect = new Button("Select seat");
    btnSelect.getStyleClass().add("btn-select-seat");

    card.getChildren().addAll(flightBox, routeBox, lblDeparture, lblSeats, spacer, lblPrice, btnSelect);
    return card;
}

}
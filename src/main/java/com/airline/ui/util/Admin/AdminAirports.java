package com.airline.ui.util.Admin;

import com.airline.flight.Airport;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

public class AdminAirports {
    private final ObservableList<Airport> airports = FXCollections.observableArrayList(AdminController.getAirports());

    public VBox getContentView() {
        Label title = new Label("Airports");
        title.getStyleClass().add("content-title");
        Label description = new Label("Airports that flights can be scheduled between.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        HBox body = new HBox(22, getTableCard(), getFormCard());
        body.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox content = new VBox(22, titleBox, body);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    @SuppressWarnings("unchecked")
    private VBox getTableCard() {
        Label cardTitle = new Label("Airports");
        cardTitle.getStyleClass().add("section-title");

        TableView<Airport> table = new TableView<>(airports);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No airports yet."));
        table.getColumns().addAll(
                textColumn("Code", Airport::getAirportCode, 70),
                textColumn("Name", Airport::getName, 200),
                textColumn("City", Airport::getCity, 110),
                textColumn("Country", Airport::getCountry, 130),
                textColumn("Departures", a -> String.valueOf(departures(a)), 100),
                textColumn("Arrivals", a -> String.valueOf(arrivals(a)), 80));

        Button removeButton = new Button("Remove airport");
        removeButton.getStyleClass().add("danger-button");
        removeButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        removeButton.setOnAction(event -> {
            Airport selected = table.getSelectionModel().getSelectedItem();
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                    "Removing this airport will cancel its scheduled flights and active bookings, "
                    + "cancel valid tickets, release seats, and attempt eligible refunds. Continue?");
            confirmation.setHeaderText("Remove " + selected.getCity() + " airport?");
            if (confirmation.showAndWait().filter(ButtonType.OK::equals).isEmpty()) {
                return;
            }

            try {
                int cancelledFlights = AdminController.removeAirport(selected);
                airports.remove(selected);
                new Alert(Alert.AlertType.INFORMATION,
                        "Airport removed. " + cancelledFlights + " flight(s) cancelled.").showAndWait();
            } catch (Exception exception) {
                new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait();
            }
        });
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(cardTitle, headerSpacer, removeButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, cardHeader, table);
        card.getStyleClass().addAll("card", "table-card");
        card.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // Counted from the flights list
    private long departures(Airport airport) {
        return AdminController.getFlightManager().getAllFlights().stream()
                .filter(f -> f.getOrigin().getAirportCode().equalsIgnoreCase(airport.getAirportCode()))
                .count();
    }

    private long arrivals(Airport airport) {
        return AdminController.getFlightManager().getAllFlights().stream()
                .filter(f -> f.getDestination().getAirportCode().equalsIgnoreCase(airport.getAirportCode()))
                .count();
    }

    private VBox getFormCard() {
        Label formTitle = new Label("New airport");
        formTitle.getStyleClass().add("section-title");

        TextField codeField = new TextField();
        codeField.setPromptText("3 letters, e.g. ASW");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Aswan International Airport");
        TextField cityField = new TextField();
        cityField.setPromptText("e.g. Aswan");
        TextField countryField = new TextField();
        countryField.setPromptText("e.g. Egypt");

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);

        Button addButton = new Button("Add airport");
        addButton.getStyleClass().add("primary-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> {
            try {
                String code = codeField.getText().trim().toUpperCase();
                if (!code.matches("[A-Z]{3}")) throw new IllegalArgumentException("Code must be exactly 3 letters.");
                for (Airport existing : AdminController.getAirports()) {
                    if (existing.getAirportCode().equalsIgnoreCase(code)) {
                        throw new IllegalArgumentException("Airport " + code + " already exists.");
                    }
                }
                // Airport checks that name, city and country are not empty
                Airport airport = new Airport(code, nameField.getText().trim(),
                        cityField.getText().trim(), countryField.getText().trim());
                AdminController.getAirports().add(airport);
                airports.add(airport);
                codeField.clear();
                nameField.clear();
                cityField.clear();
                countryField.clear();
                error.setText("");
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });

        VBox card = new VBox(14, formTitle,
                field("Code", codeField), field("Name", nameField),
                field("City", cityField), field("Country", countryField),
                error, addButton);
        card.getStyleClass().addAll("card", "form-card");
        card.setPrefWidth(278);
        card.setMinWidth(278);
        card.setMaxWidth(278);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        return card;
    }

    private VBox field(String labelText, TextField input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        input.getStyleClass().add("form-input");
        return new VBox(6, label, input);
    }

    private TableColumn<Airport, String> textColumn(String title, Function<Airport, String> getter, double width) {
        TableColumn<Airport, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }
}

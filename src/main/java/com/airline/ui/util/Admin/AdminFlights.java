package com.airline.ui.util.Admin;

import com.airline.flight.Airport;
import com.airline.flight.Flight;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Function;

public class AdminFlights {
    private static final DateTimeFormatter DEPARTURE_FMT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm");

    private final ObservableList<Flight> flights = FXCollections.observableArrayList(AdminController.getFlights());
    private TableView<Flight> table;

    public VBox getContentView() {
        // Header: title on the left, "Add flight" on the right
        Label title = new Label("Flights");
        title.getStyleClass().add("content-title");
        Label description = new Label("Schedule domestic and international flights.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        Button addButton = new Button("Add flight");
        addButton.getStyleClass().add("primary-button");
        addButton.setOnAction(e -> showAddFlightDialog());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(titleBox, headerSpacer, addButton);
        header.setAlignment(Pos.TOP_LEFT);

        // Card: "All flights" + "Remove flight", then the table
        Label tableTitle = new Label("All flights");
        tableTitle.getStyleClass().add("section-title");

        table = getFlightTable();

        Button removeButton = new Button("Remove flight");
        removeButton.getStyleClass().add("danger-button");
        removeButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        removeButton.setOnAction(e -> {
            Flight selected = table.getSelectionModel().getSelectedItem();
            AdminController.getFlights().remove(selected);
            flights.remove(selected);
        });

        Region cardSpacer = new Region();
        HBox.setHgrow(cardSpacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(tableTitle, cardSpacer, removeButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox flightsCard = new VBox(14, cardHeader, table);
        flightsCard.getStyleClass().addAll("card", "table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(flightsCard, Priority.ALWAYS);

        VBox content = new VBox(22, header, flightsCard);
        VBox.setVgrow(content, Priority.ALWAYS); // fill the content area so the table takes the remaining height
        return content;
    }

    private TableView<Flight> getFlightTable() {
        TableView<Flight> table = new TableView<>(flights);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No flights yet."));

        TableColumn<Flight, String> flightCol = textColumn("Flight", Flight::getFlightId, 90);
        TableColumn<Flight, String> routeCol = textColumn("Route",
                f -> f.getOrigin().getAirportCode() + "  →  " + f.getDestination().getAirportCode(), 120);
        TableColumn<Flight, String> depCol = textColumn("Departure",
                f -> f.getDepartureTime() == null ? "—" : DEPARTURE_FMT.format(f.getDepartureTime()), 160);
        TableColumn<Flight, String> fareCol = textColumn("Base fare",
                f -> String.format("$%,.2f", f.getBasePrice()), 110);
        TableColumn<Flight, String> priceCol = textColumn("Economy price",
                f -> String.format("$%,.2f", f.calculatePrice()), 120);

        table.getColumns().addAll(flightCol, routeCol, depCol, fareCol, priceCol);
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

    // ------------------------------------------------------- Add flight dialog

    private void showAddFlightDialog() {
        Dialog<Flight> dialog = new Dialog<>();
        dialog.setTitle("Add flight");
        dialog.initOwner(table.getScene().getWindow()); // pops out over the admin window and blocks it
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().addAll(table.getScene().getStylesheets());
        pane.getStyleClass().add("form-dialog");

        // Fields (one per Flight constructor parameter)
        TextField idField = new TextField();
        idField.setPromptText("e.g. NA120");
        TextField fareField = new TextField();
        fareField.setPromptText("e.g. 120");
        ComboBox<Airport> fromBox = airportBox("Choose origin");
        ComboBox<Airport> toBox = airportBox("Choose destination");
        DatePicker depDate = new DatePicker(LocalDate.now());
        TextField depTime = new TextField("09:00");
        DatePicker arrDate = new DatePicker(LocalDate.now());
        TextField arrTime = new TextField("10:00");
        depDate.setMaxWidth(Double.MAX_VALUE);
        arrDate.setMaxWidth(Double.MAX_VALUE);

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(14);
        form.getColumnConstraints().addAll(new ColumnConstraints(250), new ColumnConstraints(250));
        form.add(field("Flight number", idField), 0, 0);
        form.add(field("Base fare ($)", fareField), 1, 0);
        form.add(field("From", fromBox), 0, 1);
        form.add(field("To", toBox), 1, 1);
        form.add(field("Departure date", depDate), 0, 2);
        form.add(field("Departure time", depTime), 1, 2);
        form.add(field("Arrival date", arrDate), 0, 3);
        form.add(field("Arrival time", arrTime), 1, 3);
        form.add(error, 0, 4, 2, 1);
        pane.setContent(form);

        // Buttons
        ButtonType addType = new ButtonType("Add flight", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(addType, ButtonType.CANCEL);
        Button addBtn = (Button) pane.lookupButton(addType);
        addBtn.getStyleClass().add("primary-button");
        pane.lookupButton(ButtonType.CANCEL).getStyleClass().add("secondary-button");

        // Validate when "Add flight" is pressed; if something is wrong, show it and keep the dialog open
        Flight[] created = new Flight[1];
        addBtn.addEventFilter(ActionEvent.ACTION, e -> {
            try {
                if (idField.getText().trim().isEmpty()) throw new IllegalArgumentException("Enter a flight number.");
                if (fromBox.getValue() == null || toBox.getValue() == null) throw new IllegalArgumentException("Choose both airports.");
                if (depDate.getValue() == null || arrDate.getValue() == null) throw new IllegalArgumentException("Choose both dates.");

                double fare;
                try {
                    fare = Double.parseDouble(fareField.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Base fare must be a number.");
                }

                LocalDateTime departure, arrival;
                try {
                    departure = LocalDateTime.of(depDate.getValue(), LocalTime.parse(depTime.getText().trim()));
                    arrival = LocalDateTime.of(arrDate.getValue(), LocalTime.parse(arrTime.getText().trim()));
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("Times must look like 09:00.");
                }
                // Checked here too so an invalid flight doesn't increase Flight's counter
                if (!arrival.isAfter(departure)) throw new IllegalArgumentException("Arrival must be after departure.");

                // Flight's own setters check the rest (same airports, negative fare)
                created[0] = new NewFlight(idField.getText().trim(), fare,
                        fromBox.getValue(), toBox.getValue(), departure, arrival);
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                e.consume(); // stops the dialog from closing
            }
        });

        dialog.setResultConverter(button -> button == addType ? created[0] : null);

        dialog.showAndWait().ifPresent(flight -> {
            AdminController.getFlights().add(flight);
            flights.add(flight);
        });
    }

    private VBox field(String labelText, Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, label, input);
    }

    private ComboBox<Airport> airportBox(String prompt) {
        ComboBox<Airport> box = new ComboBox<>(FXCollections.observableArrayList(AdminController.getAirports()));
        box.setPromptText(prompt);
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(Airport airport) {
                return airport == null ? "" : airport.getAirportCode();
            }

            @Override
            public Airport fromString(String text) {
                return null;
            }
        });
        return box;
    }

    // Flight is abstract, so the dialog needs a concrete class.
    // Replace with your real subclass (e.g. DomesticFlight) when you have one.
    private static class NewFlight extends Flight {
        NewFlight(String id, double price, Airport from, Airport to, LocalDateTime dep, LocalDateTime arr) {
            super(id, price, from, to, dep, arr);
        }

        @Override
        public double calculatePrice() { return basePrice; }

        @Override
        public String displayInfo() { return flightId; }
    }
}

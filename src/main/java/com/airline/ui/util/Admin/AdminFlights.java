package com.airline.ui.util.Admin;

import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.flight.Flight;
import com.airline.flight.FlightManager;
import com.airline.flight.InternationalFlight;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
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

    private final FlightManager manager = AdminController.getFlightManager();
    private final ObservableList<Flight> flights = FXCollections.observableArrayList(manager.getAllFlights());
    private TableView<Flight> table;

    public VBox getContentView() {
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

        Label tableTitle = new Label("All flights");
        tableTitle.getStyleClass().add("section-title");

        table = getFlightTable();

        Button cancelButton = new Button("Cancel flight");
        cancelButton.getStyleClass().add("danger-button");
        cancelButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        cancelButton.setOnAction(e -> {
            Flight selected = table.getSelectionModel().getSelectedItem();
            if (selected == null || selected.getStatus() == com.airline.flight.FlightStatus.CANCELLED) return;
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                    "Cancel flight " + selected.getFlightId() + "? Active bookings and tickets will also be cancelled.",
                    ButtonType.CANCEL, ButtonType.OK);
            confirmation.setHeaderText("Cancel flight");
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
            try {
                AdminController.cancelFlight(selected.getFlightId());
                table.refresh();
            } catch (Exception exception) {
                new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait();
            }
        });

        Region cardSpacer = new Region();
        HBox.setHgrow(cardSpacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(tableTitle, cardSpacer, cancelButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox flightsCard = new VBox(14, cardHeader, table);
        flightsCard.getStyleClass().addAll("card", "table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(flightsCard, Priority.ALWAYS);

        VBox content = new VBox(22, header, flightsCard);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private TableView<Flight> getFlightTable() {
        TableView<Flight> table = new TableView<>(flights);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No flights yet."));

        table.getColumns().addAll(
                textColumn("Flight", Flight::getFlightId, 90),
                textColumn("Route", f -> f.getOrigin().getAirportCode() + "  →  " + f.getDestination().getAirportCode(), 120),
                textColumn("Departure", f -> f.getDepartureTime() == null ? "—" : DEPARTURE_FMT.format(f.getDepartureTime()), 160),
                textColumn("Type", this::typeOf, 110),
                textColumn("Status", f -> f.getStatus().toString(), 100),
                textColumn("Base fare", f -> money(f.getBasePrice()), 100),
                textColumn("Tax", f -> money(taxOf(f)), 90),
                textColumn("Economy price", f -> money(f.calculatePrice()), 120));
        return table;
    }

    private String typeOf(Flight f) {
        if (f instanceof DomesticFlight) return "Domestic";
        if (f instanceof InternationalFlight) return "International";
        return "—";
    }

    private double taxOf(Flight f) {
        if (f instanceof DomesticFlight) return ((DomesticFlight) f).getDomesticTax();
        if (f instanceof InternationalFlight) return ((InternationalFlight) f).getInternationalTax();
        return 0;
    }

    private String money(double value) {
        return String.format("$%,.2f", value);
    }

    private TableColumn<Flight, String> textColumn(String title, Function<Flight, String> getter, double width) {
        TableColumn<Flight, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }

    private void showAddFlightDialog() {
        Dialog<Flight> dialog = new Dialog<>();
        dialog.setTitle("Add flight");
        dialog.initOwner(table.getScene().getWindow());
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().addAll(table.getScene().getStylesheets());
        pane.getStyleClass().add("form-dialog");

        ToggleGroup typeGroup = new ToggleGroup();
        ToggleButton domesticBtn = new ToggleButton("Domestic");
        ToggleButton internationalBtn = new ToggleButton("International");
        for (ToggleButton b : new ToggleButton[]{domesticBtn, internationalBtn}) {
            b.setToggleGroup(typeGroup);
            b.getStyleClass().add("segment-button");
        }
        domesticBtn.setSelected(true);
        typeGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) oldT.setSelected(true);
        });
        HBox segmented = new HBox(4, domesticBtn, internationalBtn);
        segmented.getStyleClass().add("segmented");
        segmented.setMaxWidth(Region.USE_PREF_SIZE);

        TextField idField = new TextField();
        idField.setPromptText("e.g. NA120");
        TextField fareField = new TextField();
        fareField.setPromptText("e.g. 120");
        ComboBox<Airport> fromBox = airportBox("Choose origin");
        ComboBox<Airport> toBox = airportBox("Choose destination");
        DatePicker depDate = new DatePicker(LocalDate.now().plusDays(1));
        TextField depTime = new TextField("09:00");
        DatePicker arrDate = new DatePicker(LocalDate.now().plusDays(1));
        TextField arrTime = new TextField("10:00");
        TextField taxField = new TextField();
        taxField.setPromptText("e.g. 15");
        TextField visaField = new TextField();
        visaField.setPromptText("e.g. Visa required");

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);

        VBox visaBox = field("Visa requirements", visaField);
        visaBox.visibleProperty().bind(internationalBtn.selectedProperty());
        visaBox.managedProperty().bind(internationalBtn.selectedProperty());

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(14);
        form.getColumnConstraints().addAll(new ColumnConstraints(250), new ColumnConstraints(250));
        form.add(field("Flight type", segmented), 0, 0, 2, 1);
        form.add(field("Flight number", idField), 0, 1);
        form.add(field("Base fare ($)", fareField), 1, 1);
        form.add(field("From", fromBox), 0, 2);
        form.add(field("To", toBox), 1, 2);
        form.add(field("Departure date", depDate), 0, 3);
        form.add(field("Departure time", depTime), 1, 3);
        form.add(field("Arrival date", arrDate), 0, 4);
        form.add(field("Arrival time", arrTime), 1, 4);
        form.add(field("Tax ($)", taxField), 0, 5);
        form.add(visaBox, 1, 5);
        form.add(error, 0, 6, 2, 1);
        pane.setContent(form);

        ButtonType addType = new ButtonType("Add flight", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(addType, ButtonType.CANCEL);
        Button addBtn = (Button) pane.lookupButton(addType);
        addBtn.getStyleClass().add("primary-button");
        pane.lookupButton(ButtonType.CANCEL).getStyleClass().add("secondary-button");

        Flight[] created = new Flight[1];
        addBtn.addEventFilter(ActionEvent.ACTION, e -> {
            try {
                String id = idField.getText().trim();
                if (id.isEmpty()) throw new IllegalArgumentException("Enter a flight number.");
                if (manager.findFlight(id) != null) {
                    throw new IllegalArgumentException("A flight with this number already exists.");
                }
                if (fromBox.getValue() == null || toBox.getValue() == null) throw new IllegalArgumentException("Choose both airports.");
                if (depDate.getValue() == null || arrDate.getValue() == null) throw new IllegalArgumentException("Choose both dates.");

                double fare = parseMoney(fareField.getText(), "Base fare");
                double tax = parseMoney(taxField.getText(), "Tax");

                boolean international = internationalBtn.isSelected();
                String visa = visaField.getText().trim();
                if (international && visa.isEmpty()) throw new IllegalArgumentException("Enter the visa requirements.");

                LocalDateTime departure, arrival;
                try {
                    departure = LocalDateTime.of(depDate.getValue(), LocalTime.parse(depTime.getText().trim()));
                    arrival = LocalDateTime.of(arrDate.getValue(), LocalTime.parse(arrTime.getText().trim()));
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("Times must look like 09:00.");
                }
                if (!departure.isAfter(LocalDateTime.now())) {
                    throw new IllegalArgumentException("Departure must be in the future.");
                }
                if (!arrival.isAfter(departure)) throw new IllegalArgumentException("Arrival must be after departure.");

                if (international) {
                    created[0] = new InternationalFlight(id, fare, fromBox.getValue(), toBox.getValue(),
                            tax, visa, departure, arrival);
                } else {
                    created[0] = new DomesticFlight(id, fare, fromBox.getValue(), toBox.getValue(),
                            tax, departure, arrival);
                }
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                e.consume(); 
            }
        });

        dialog.setResultConverter(button -> button == addType ? created[0] : null);

        dialog.showAndWait().ifPresent(flight -> {
            try {
                AdminController.addFlight(flight);
                flights.add(flight);
            } catch (IllegalArgumentException exception) {
                new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait();
            }
        });
    }

    private double parseMoney(String text, String name) {
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a number.");
        }
        if (value < 0) throw new IllegalArgumentException(name + " cannot be negative.");
        return value;
    }

    private VBox field(String labelText, Node input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        if (input instanceof Region) {
            ((Region) input).setMaxWidth(input instanceof HBox ? Region.USE_PREF_SIZE : Double.MAX_VALUE);
        }
        if (input instanceof TextField || input instanceof ComboBox || input instanceof DatePicker) {
            input.getStyleClass().add("form-input");
        }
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
}

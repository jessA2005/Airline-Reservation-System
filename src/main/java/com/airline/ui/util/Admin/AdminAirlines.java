package com.airline.ui.util.Admin;

import com.airline.flight.Airline;
import com.airline.flight.AirlineManager;
import com.airline.ui.controller.AdminController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

public class AdminAirlines {
    private final AirlineManager manager = AdminController.getAirlineManager();
    private final ObservableList<Airline> airlines = FXCollections.observableArrayList(manager.getAllAirlines());

    public VBox getContentView() {
        Label title = new Label("Airlines");
        title.getStyleClass().add("content-title");
        Label description = new Label("Carriers that operate flights in the network.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        // Table card on the left, "New airline" form card on the right
        HBox body = new HBox(22, getTableCard(), getFormCard());
        body.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox content = new VBox(22, titleBox, body);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private VBox getTableCard() {
        Label cardTitle = new Label("Airlines");
        cardTitle.getStyleClass().add("section-title");

        TableView<Airline> table = getTable();

        Button removeButton = new Button("Remove airline");
        removeButton.getStyleClass().add("danger-button");
        removeButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        removeButton.setOnAction(e -> {
            Airline selected = table.getSelectionModel().getSelectedItem();
            manager.removeAirline(selected.getAirlineId());
            airlines.remove(selected);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(cardTitle, spacer, removeButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, cardHeader, table);
        card.getStyleClass().addAll("card", "table-card");
        card.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private TableView<Airline> getTable() {
        TableView<Airline> table = new TableView<>(airlines);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No airlines yet."));

        table.getColumns().addAll(
                textColumn("Code", Airline::getAirlineId, 80),
                textColumn("Name", Airline::getName, 190),
                textColumn("Country", Airline::getCountry, 190));
        return table;
    }

    private VBox getFormCard() {
        Label formTitle = new Label("New airline");
        formTitle.getStyleClass().add("section-title");

        TextField codeField = new TextField();
        codeField.setPromptText("e.g. NA");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Nile Air");
        TextField countryField = new TextField();
        countryField.setPromptText("e.g. Egypt");

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);

        Button addButton = new Button("Add airline");
        addButton.getStyleClass().add("primary-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> {
            try {
                // Airline checks empty values; AirlineManager checks duplicate IDs
                Airline airline = new Airline(codeField.getText().trim().toUpperCase(),
                        nameField.getText().trim(), countryField.getText().trim());
                manager.addAirline(airline);
                airlines.add(airline);
                codeField.clear();
                nameField.clear();
                countryField.clear();
                error.setText("");
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });

        VBox card = new VBox(14, formTitle,
                field("Code", codeField), field("Name", nameField), field("Country", countryField),
                error, addButton);
        card.getStyleClass().addAll("card", "form-card");
        card.setPrefWidth(298);
        card.setMinWidth(298);
        card.setMaxWidth(298);
        card.setMaxHeight(Region.USE_PREF_SIZE); // keep its own height instead of stretching
        return card;
    }

    private VBox field(String labelText, TextField input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        input.getStyleClass().add("form-input");
        return new VBox(6, label, input);
    }

    private TableColumn<Airline, String> textColumn(String title, Function<Airline, String> getter, double width) {
        TableColumn<Airline, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }
}

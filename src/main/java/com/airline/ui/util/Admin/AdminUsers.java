package com.airline.ui.util.Admin;

import com.airline.booking.BookingStatus;
import com.airline.ui.controller.AdminController;
import com.airline.user.Admin;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import com.airline.user.User;
import com.airline.user.UserManager;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

public class AdminUsers {
    private final UserManager manager = AdminController.getUserManager();
    private final ObservableList<User> users = FXCollections.observableArrayList(manager.getAllUsers());

    public VBox getContentView() {
        Label title = new Label("Users");
        title.getStyleClass().add("content-title");
        Label description = new Label("Administrators and passengers with an account.");
        description.getStyleClass().add("content-description");
        VBox titleBox = new VBox(4, title, description);

        Label tableTitle = new Label("All users");
        tableTitle.getStyleClass().add("section-title");

        TableView<User> table = getUserTable();

        // Disabled until a row is selected; administrators can't be removed from here
        Button removeButton = new Button("Remove user");
        removeButton.getStyleClass().add("danger-button");
        removeButton.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            User selected = table.getSelectionModel().getSelectedItem();
            return selected == null || selected instanceof Admin;
        }, table.getSelectionModel().selectedItemProperty()));
        removeButton.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            manager.removeUser(selected.getUserId());
            users.remove(selected);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox cardHeader = new HBox(tableTitle, spacer, removeButton);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, cardHeader, table);
        card.getStyleClass().addAll("card", "table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        VBox content = new VBox(22, titleBox, card);
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private TableView<User> getUserTable() {
        TableView<User> table = new TableView<>(users);
        table.getStyleClass().add("departures-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);
        table.setPlaceholder(new Label("No users yet."));

        table.getColumns().addAll(
                textColumn("ID", u -> "#" + u.getUserId(), 60),
                textColumn("Name", User::getName, 140),
                textColumn("Email", User::getEmail, 190),
                textColumn("Role", this::roleOf, 150),
                textColumn("Passport", this::passportOf, 110),
                textColumn("Membership", this::membershipOf, 140),
                textColumn("Active bookings", this::activeBookingsOf, 120));
        return table;
    }

    private String roleOf(User u) {
        if (u instanceof Admin) return "Administrator";
        if (u instanceof FrequentFlyerPassenger) return "Frequent Flyer";
        if (u instanceof StandardPassenger) return "Standard Passenger";
        return "User";
    }

    private String passportOf(User u) {
        return u instanceof Passenger ? ((Passenger) u).getPassportNumber() : "—";
    }

    private String membershipOf(User u) {
        if (u instanceof FrequentFlyerPassenger) {
            FrequentFlyerPassenger p = (FrequentFlyerPassenger) u;
            return p.getMembershipLevel() + " · " + String.format("%,d pts", p.getLoyaltyPoints());
        }
        return "—";
    }

    // Bookings of this passenger that are not cancelled
    private String activeBookingsOf(User u) {
        if (!(u instanceof Passenger)) return "—";
        long active = AdminController.getBookingManager().getBookingsForPassenger((Passenger) u).stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .count();
        return String.valueOf(active);
    }

    private TableColumn<User, String> textColumn(String title, Function<User, String> getter, double width) {
        TableColumn<User, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setReorderable(false);
        return col;
    }
}

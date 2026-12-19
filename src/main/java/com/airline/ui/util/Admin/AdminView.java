package com.airline.ui.util.Admin;

import com.airline.ui.controller.AdminController;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.user.Admin;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminView {
    private final SceneNavigator navigator;
    private final Admin admin;
    private AdminController controller;

    public AdminView(SceneNavigator navigator, Admin admin) {
        if (navigator == null) {
            throw new IllegalArgumentException("SceneNavigator is required.");
        }
        if (admin == null) {
            throw new IllegalArgumentException("Authenticated admin is required.");
        }
        this.navigator = navigator;
        this.admin = admin;
    }

    public Scene getScene() {
        StackPane overviewlayout = new StackPane();
        overviewlayout.getStyleClass().add("overlayout");

        HBox hbox = new HBox();
        hbox.getStyleClass().add("adminShell");

        // Empty area on the right; the controller puts each page's content in it
        VBox contentBox = new VBox();
        contentBox.getStyleClass().add("main-content");

        controller = new AdminController(navigator, contentBox, admin);

        VBox sidebar = getSideBar();
        controller.goTo("Overview"); // first page shown

        hbox.getChildren().addAll(sidebar, contentBox);
        HBox.setHgrow(contentBox, Priority.ALWAYS);
        overviewlayout.getChildren().add(hbox);

        Scene adminOverview = new Scene(overviewlayout, 1200, 700);
        adminOverview.getStylesheets().add(getClass().getResource("/com/airline/ui/css/style.css").toExternalForm());

        return adminOverview;
    }

    private VBox getSideBar() {
        VBox sidePanel = new VBox();
        sidePanel.getStyleClass().add("passenger-sidepanel");

        Label menuLabel = new Label("MENU");
        menuLabel.getStyleClass().add("menu-label");

        sidePanel.getChildren().add(menuLabel);

        String[] items = { "Overview", "Flights", "Airlines", "Airports", "Users", "Bookings", "Payments" };
        List<Button> navButtons = new ArrayList<>();
        for (int i = 0; i < items.length; i++) {
            String item = items[i];
            Button btn = new Button(item);
            btn.getStyleClass().add("nav-button");
            if (i == 0) {
                btn.getStyleClass().add("active");
            }
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> {
                for (Button other : navButtons) {
                    other.getStyleClass().remove("active");
                }
                btn.getStyleClass().add("active");
                controller.goTo(item);
            });
            navButtons.add(btn);
            sidePanel.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnSignout = new Button("Sign out");
        btnSignout.getStyleClass().add("signout-button");
        btnSignout.setMaxWidth(Double.MAX_VALUE);
        btnSignout.setOnAction(e -> controller.logout());

        sidePanel.getChildren().addAll(spacer, btnSignout);
        return sidePanel;
    }
}
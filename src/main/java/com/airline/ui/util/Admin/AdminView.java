package com.airline.ui.util.Admin;

import com.airline.ui.controller.AdminController;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.user.Admin;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;

public class AdminView {
    private final SceneNavigator navigator;
    private final Admin admin;
    private AdminController controller;

    public AdminView(SceneNavigator navigator, Admin admin) {
        this.navigator = navigator;
        if (admin == null) {
            throw new IllegalArgumentException("Authenticated admin is required.");
        }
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

        Scene adminOverview = new Scene(overviewlayout, 1024, 640);
        adminOverview.getStylesheets().add(getClass().getResource("/com/airline/ui/css/style.css").toExternalForm());

        return adminOverview;
    }

    private VBox getSideBar() {
        VBox vbox = new VBox();
        vbox.getStyleClass().add("adminSidePanel");
        vbox.setMaxWidth(400);
        vbox.setPrefWidth(250);
        vbox.setMinWidth(220);
        vbox.setAlignment(Pos.TOP_LEFT);

        Image logoImg = new Image(getClass().getResourceAsStream("/com/airline/ui/images/logo.png"));
        ImageView logoView = new ImageView(logoImg);
        logoView.setFitHeight(24);      // CSS can't size an ImageView, so it's done here
        logoView.setPreserveRatio(true);
        logoView.getStyleClass().add("logo-icon");

        Label brand = new Label("AeroBook");
        brand.getStyleClass().add("logo-text");

        HBox logo = new HBox(8, logoView, brand);
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.getStyleClass().add("logo-box");

        Label menuTitle = new Label("MENU");
        menuTitle.getStyleClass().add("menu-title");

        VBox menu = new VBox(4);
        ToggleGroup group = new ToggleGroup();
        String[] items = {"Overview", "Flights", "Airlines", "Airports", "Users", "Bookings", "Payments"};
        for (String item : items) {
            ToggleButton btn = new ToggleButton(item);
            btn.getStyleClass().add("menu-item");
            btn.setToggleGroup(group);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> controller.goTo(item));
            menu.getChildren().add(btn);
        }
        group.getToggles().get(0).setSelected(true);

        group.selectedToggleProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) oldValue.setSelected(true);
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Circle circle = new Circle(18);
        circle.getStyleClass().add("avatar-circle");
        Label initials = new Label("SA");
        initials.getStyleClass().add("avatar-text");
        StackPane avatar = new StackPane(circle, initials);

        Label name = new Label("System Admin");
        name.getStyleClass().add("user-name");
        Label role = new Label("Administrator");
        role.getStyleClass().add("user-role");
        VBox names = new VBox(2, name, role);

        HBox userInfo = new HBox(10, avatar, names);
        userInfo.setAlignment(Pos.CENTER_LEFT);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("logout-button");
        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setOnAction(e -> controller.logout());

        vbox.getChildren().addAll(logo, menuTitle, menu, spacer, userInfo, logoutButton);
        return vbox;
    }
}

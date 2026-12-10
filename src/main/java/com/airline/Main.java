package com.airline;

import com.airline.ui.LoginView;
import com.airline.system.AirlineSystem;
import com.airline.user.Admin;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.StandardPassenger;
import com.airline.user.UserManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Seed demo users before the login controller reads the shared UserManager.
        seedDemoAccounts(AirlineSystem.getInstance().getUserManager());
        LoginView loginView = new LoginView();
        primaryStage.setTitle("Airline");
        primaryStage.setScene(loginView.getScene(primaryStage));
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void seedDemoAccounts(UserManager userManager) {
        // The project currently keeps users in memory, so demo users must be recreated at startup.
        if (!userManager.getAllUsers().isEmpty()) {
            return;
        }

        userManager.registerUser(new Admin(
                "Demo Admin", "admin@mail.com", "admin123456789", "DEMO-ADMIN"));
        userManager.registerUser(new StandardPassenger(
                "Demo Passenger", "passenger@mail.com", "pass123456789", "DEMOPASS", "+20 100 000 0001"));
        userManager.registerUser(new FrequentFlyerPassenger(
                "Demo Flyer", "flyer@mail.com", "flyer123456789", "DEMOFLYER", "+20 100 000 0002", 0, "Bronze"));
    }

}

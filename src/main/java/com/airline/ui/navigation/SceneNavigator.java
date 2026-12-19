package com.airline.ui.navigation;

import com.airline.system.AirlineSystem;
import com.airline.ui.*;
import com.airline.ui.passenger.PassengerView;
import com.airline.ui.util.Admin.AdminView;
import com.airline.user.Passenger;
import com.airline.user.Admin;
import javafx.stage.Stage;

public class SceneNavigator {
    private final Stage stage;
    private final AirlineSystem system;

    public SceneNavigator(Stage stage, AirlineSystem system) {
        if (stage == null) {
            throw new IllegalArgumentException("stage must not be null");
        }
        if (system == null) {
            throw new IllegalArgumentException("system must not be null");
        }
        this.stage = stage;
        this.system = system;
    }

    public void showLogin() {
        LoginView loginView = new LoginView(this, system.getUserManager());
        stage.setScene(loginView.getScene());
    }

    public void showSignup() {
        SignupView signupView = new SignupView(this, system.getUserManager());
        stage.setScene(signupView.getScene());
    }

    public void showPassenger(Passenger passenger) {
        PassengerView passengerView = new PassengerView(passenger, this, system);
        stage.setScene(passengerView.getScene());
    }

    public void showAdmin(Admin admin) {
        if (admin == null) {
            throw new IllegalArgumentException("Authenticated admin is required.");
        }
        AdminView adminView = new AdminView(this, admin);

        stage.setScene(adminView.getScene());
    }
}

package com.airline.ui.navigation;

import com.airline.system.AirlineSystem;
import com.airline.ui.util.Login.*;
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
}

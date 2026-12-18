package com.airline.ui.controller;

import com.airline.ui.navigation.SceneNavigator;
import com.airline.ui.passenger.PassengerView;
import com.airline.user.Passenger;
import com.airline.user.User;
import com.airline.user.UserManager;


import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    private final TextField emailField;
    private final PasswordField passwordField;
    private final UserManager userManager;
    private final SceneNavigator navigator;

    public LoginController(
            TextField emailField,
            PasswordField passwordField,
            UserManager userManager,
            SceneNavigator navigator) {

        this.emailField = emailField;
        this.passwordField = passwordField;
        this.userManager = userManager;
        this.navigator = navigator;
    }

    public void onLoginBtnClicked() {
        
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.trim().isEmpty() || password.trim().isEmpty()) {
            showMessage(Alert.AlertType.WARNING, "Empty Fields",
                    "You can't leave the email or password empty.");
            return;
        }

        try {
            User user = userManager.authenticate(email, password);

            if (user == null) {
                showMessage(Alert.AlertType.ERROR, "Login Failed",
                        "Incorrect email or password.");
            } else {
                showMessage(Alert.AlertType.INFORMATION, "Login Successful",
                        "Welcome!");
                if (user instanceof Passenger passenger) {
                    Stage stage = (Stage) emailField.getScene().getWindow();
                    stage.setScene(new PassengerView(passenger).getScene(stage));
                }
            }
        } catch (IllegalArgumentException e) {
            showMessage(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    public void fillDemoAccount(String email, String password) {
        emailField.setText(email);
        passwordField.setText(password);
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

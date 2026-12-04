package com.airline.ui.controller;

import com.airline.system.AirlineSystem;
import com.airline.user.User;
import com.airline.user.UserManager;


import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private final TextField emailField;
    private final PasswordField passwordField;
    private final UserManager userManager = AirlineSystem.getInstance().getUserManager();

    public LoginController(TextField emailField, PasswordField passwordField) {
        this.emailField = emailField;
        this.passwordField = passwordField;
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
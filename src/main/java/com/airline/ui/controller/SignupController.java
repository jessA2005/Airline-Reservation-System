package com.airline.ui.controller;

import com.airline.ui.navigation.SceneNavigator;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import com.airline.user.UserManager;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

public final class SignupController {
    private final SceneNavigator navigator;
    private final UserManager userManager;
    private final TextField fullNameField;
    private final TextField emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final TextField passportField;
    private final TextField phoneField;
    private final ToggleButton frequentFlyerButton;

    public SignupController(
            SceneNavigator navigator,
            UserManager userManager,
            TextField fullNameField,
            TextField emailField,
            PasswordField passwordField,
            PasswordField confirmPasswordField,
            TextField passportField,
            TextField phoneField,
            ToggleButton frequentFlyerButton) {

        this.navigator = navigator;
        this.userManager = userManager;
        this.fullNameField = fullNameField;
        this.emailField = emailField;
        this.passwordField = passwordField;
        this.confirmPasswordField = confirmPasswordField;
        this.passportField = passportField;
        this.phoneField = phoneField;
        this.frequentFlyerButton = frequentFlyerButton;
    }

    public void onCreateAccountClicked() {
        String name = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmedPassword = confirmPasswordField.getText();
        String passportNumber = passportField.getText().trim();
        String phoneNumber = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.trim().isEmpty()
                || confirmedPassword.isEmpty() || passportNumber.isEmpty() || phoneNumber.isEmpty()) {
            showMessage(Alert.AlertType.WARNING, "Missing information", "Please fill in every field.");
            return;
        }
        if (password.length() < 6) {
            showMessage(Alert.AlertType.WARNING, "Password too short", "Use at least 6 characters.");
            return;
        }
        if (!password.equals(confirmedPassword)) {
            showMessage(Alert.AlertType.WARNING, "Passwords do not match", "Enter the same password in both fields.");
            return;
        }

        try {

            Passenger passenger = frequentFlyerButton.isSelected() ?
             new FrequentFlyerPassenger(name, email, password, passportNumber, phoneNumber, 0, "Bronze")
            : new StandardPassenger(name, email, password, passportNumber, phoneNumber);

            String result = userManager.registerUser(passenger);
            printRegisteredUsers();
            showMessage(Alert.AlertType.INFORMATION, "Account created", result);

            navigator.showLogin();
            
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.ERROR, "Could not create account", exception.getMessage());
        }
    }

    private void printRegisteredUsers() {
        System.out.println("\n=== Registered users ===");
        userManager.getAllUsers().forEach(user ->
                System.out.println(user.getClass().getSimpleName() + " | " + user.getProfile()));
        System.out.println("========================\n");
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

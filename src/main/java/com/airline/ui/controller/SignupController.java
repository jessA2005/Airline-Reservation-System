package com.airline.ui.controller;

import com.airline.system.AirlineSystem;
import com.airline.ui.LoginView;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import com.airline.user.UserManager;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

public final class SignupController {
    private final Stage primaryStage;
    private final TextField fullNameField;
    private final TextField emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final TextField passportField;
    private final TextField phoneField;
    private final ToggleButton frequentFlyerButton;
   
    private final UserManager userManager = AirlineSystem.getInstance().getUserManager();

    public SignupController(
            Stage primaryStage,
            TextField fullNameField,
            TextField emailField,
            PasswordField passwordField,
            PasswordField confirmPasswordField,
            TextField passportField,
            TextField phoneField,
            ToggleButton frequentFlyerButton) {
        this.primaryStage = primaryStage;
        this.fullNameField = fullNameField;
        this.emailField = emailField;
        this.passwordField = passwordField;
        this.confirmPasswordField = confirmPasswordField;
        this.passportField = passportField;
        this.phoneField = phoneField;
        this.frequentFlyerButton = frequentFlyerButton;
    }

    /** Validate the form, build the selected passenger subtype, and register it. */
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

            Passenger passenger = frequentFlyerButton.isSelected()
                    ? new FrequentFlyerPassenger(name, email, password, passportNumber, phoneNumber, 0, "Bronze")
                    : new StandardPassenger(name, email, password, passportNumber, phoneNumber);
            String result = userManager.registerUser(passenger);
            printRegisteredUsers();
            showMessage(Alert.AlertType.INFORMATION, "Account created", result);
            primaryStage.setScene(new LoginView().getScene(primaryStage));
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.ERROR, "Could not create account", exception.getMessage());
        }
    }

    // Print only profile details; passwords, passport numbers and phone numbers stay private.
    //will be removed after thorough testing of gui.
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

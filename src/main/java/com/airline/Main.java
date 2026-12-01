package com.airline;

import com.airline.user.*;
import com.airline.booking.*;
import com.airline.flight.*;
import com.airline.payment.*;
import com.airline.ticket.*;

import javafx.application.*;
import javafx.beans.property.*;
import javafx.scene.control.*;
import javafx.geometry.*;
import javafx.scene.layout.*;
import javafx.scene.image.*;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private final UserManager userManager = new UserManager();
    private final AirlineManager airlineManager = new AirlineManager();
    private final FlightManager flightManager = new FlightManager();
    private final BookingManager bookingManager = new BookingManager();
    private final PaymentManager paymentManager = new PaymentManager();
    private final TicketManager ticketManager = new TicketManager();

    public void start(Stage primarystage) {

        BorderPane loginlayout = new BorderPane();
        loginlayout.setStyle("-fx-background-color: #F4F4F4");

        HBox title = new HBox(12);
        title.setAlignment(Pos.CENTER_LEFT);
        title.setPadding(new Insets(0, 20, 0, 20));
        title.setStyle("-fx-background-color: #5345F2");

        ImageView logo = new ImageView("file:/D:/logo.jpg");
        logo.setFitWidth(40);
        logo.setFitHeight(40);
        logo.setPreserveRatio(true);

        Label titleLabel = new Label("Airline Reservation System");
        titleLabel.setStyle(
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
            );
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Button signUpBtn = new Button("Sign Up");
        signUpBtn.setStyle(
                "-fx-text-fill: #5345F2;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 8px;" +
                "-fx-background-color: #ffffff;" +
                "-fx-cursor: hand;");

        signUpBtn.setOnMouseEntered(e -> {
            signUpBtn.setStyle(
                "-fx-background-color: #EEF0FF;" +
                "-fx-text-fill: #3F32C9;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        });

        signUpBtn.setOnMouseExited(e -> {
            signUpBtn.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: #5345F2;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        });

        title.getChildren().addAll(logo, titleLabel, signUpBtn);

        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(10, 20, 20, 20));

        ImageView loginPhoto = new ImageView("file:/D:/loginphoto.png");
        loginPhoto.setFitWidth(520);
        loginPhoto.setPreserveRatio(true);

        VBox loginBox = new VBox(10);
        loginBox.setAlignment(Pos.CENTER_LEFT);
        loginBox.setPadding(new Insets(25));
        loginBox.setMaxWidth(450);
        loginBox.setMaxHeight(240);
        loginBox.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-border-color: #D0D5DD;" +
            "-fx-border-width: 1.5px;" +
            "-fx-border-radius: 10px;" +
            "-fx-background-radius: 10px;");

        Label loginLabel = new Label("Login");
        loginLabel.setStyle(
                "-fx-text-fill: #5345F2;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;"
            );
        loginLabel.setMaxWidth(Double.MAX_VALUE);
        loginLabel.setAlignment(Pos.CENTER);


        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();
        passField.setPromptText("password");

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
            "-fx-background-color: #5345F2;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10;" +
            "-fx-background-radius: 6px;" +
            "-fx-cursor: hand;");

        loginBtn.setOnMouseEntered(e -> {
            loginBtn.setStyle(
                "-fx-text-fill: #ffffff;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 8px;" +
                "-fx-background-color: #675AF5;" +
                "-fx-cursor: hand;");
        });

        loginBtn.setOnMouseExited(e -> {
            loginBtn.setStyle(
                    "-fx-text-fill: #ffffff;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 8 16 8 16;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-background-color: #5345F2;" +
                    "-fx-cursor: hand;");
        });

        loginBtn.setOnAction(e -> {
            String email = emailField.getText();
            String password = passField.getText();

            try {
                User user = userManager.authenticate(email, password);

                if (user != null) {
                    if (user instanceof Admin) {
                        showAlert(Alert.AlertType.INFORMATION, "Login Successful", "Welcome Admin: " + user.getName());
                        user.login();
                    } else {
                        showAlert(Alert.AlertType.INFORMATION, "Login Successful", "Welcome Passenger" + user.getName());
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect email or password.");
                }
            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.WARNING, "Input Error", ex.getMessage());
            }
        });


        loginBox.getChildren().addAll(
                loginLabel,
                emailLabel,
                emailField,
                passLabel,
                passField,
                loginBtn);
                
        centerBox.getChildren().addAll(loginPhoto, loginBox);

        Scene loginScene = new Scene(loginlayout, 1000, 680);

        loginPhoto.fitHeightProperty().bind(loginScene.heightProperty().multiply(0.32));
        loginBox.prefWidthProperty().bind(loginScene.widthProperty().multiply(0.45));
        loginBox.setMinWidth(320);

        title.prefHeightProperty().bind(loginScene.heightProperty().multiply(0.08));
        title.setMinHeight(55);
        title.setMaxHeight(120);

        loginlayout.setTop(title);
        loginlayout.setCenter(centerBox);

        primarystage.setMinWidth(440);
        primarystage.setMinHeight(550);
        primarystage.setScene(loginScene);
        primarystage.show();

    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {

        launch(args);
    }
}

package com.airline.ui;

import com.airline.ui.controller.LoginController;
import com.airline.user.FrequentFlyerPassenger;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Airline");
        primaryStage.setScene(getScene(primaryStage));
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public Scene getScene(Stage primaryStage) {
        StackPane mainlayout = new StackPane();
        mainlayout.getStyleClass().add("mainlayout");

        HBox loginlayout = new HBox();
        loginlayout.getStyleClass().add("loginlayout");
        loginlayout.setPrefSize(820, 560);
        loginlayout.setMaxSize(820, 560);

        VBox sidePanel = new VBox(20);
        sidePanel.getStyleClass().add("sidePanel");
        sidePanel.setPrefWidth(340);
        sidePanel.setMinWidth(340);
        sidePanel.setAlignment(Pos.CENTER);
        sidePanel.setPadding(new Insets(36));

        Image logoImg = new Image(getClass().getResourceAsStream("images/logo.png"));
        ImageView logoView = new ImageView(logoImg);
        logoView.setFitWidth(140);
        logoView.setFitHeight(140);
        logoView.setPreserveRatio(true);

        Label sloganTitle = new Label("Your next journey\nstarts here.");
        sloganTitle.getStyleClass().add("slogan-title");
        sloganTitle.setWrapText(true);
        sloganTitle.setMaxWidth(Double.MAX_VALUE);

        sidePanel.getChildren().addAll(logoView, sloganTitle);

        VBox loginPanel = new VBox();
        loginPanel.getStyleClass().add("loginPanel");
        HBox.setHgrow(loginPanel, Priority.ALWAYS);
        loginPanel.setAlignment(Pos.CENTER_LEFT);
        loginPanel.setPadding(new Insets(40, 65, 40, 65));

        Label welcomelabel = new Label("Welcome");
        welcomelabel.getStyleClass().add("welcomelabel");
        VBox.setMargin(welcomelabel, new Insets(0, 0, 10, 0));

        Label emaillabel = new Label("Email");
        emaillabel.getStyleClass().add("field-label");
        VBox.setMargin(emaillabel, new Insets(0, 0, 4, 0));

        TextField emailField = new TextField();
        emailField.setPromptText("airline@example.com");
        emailField.getStyleClass().add("input-field");
        VBox.setMargin(emailField, new Insets(0, 0, 12, 0));

        Label passwordlabel = new Label("Password");
        passwordlabel.getStyleClass().add("field-label");
        VBox.setMargin(passwordlabel, new Insets(0, 0, 4, 0));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Your password");
        passwordField.getStyleClass().add("input-field");

        Button signinButton = new Button("Sign in");
        signinButton.getStyleClass().add("signin-button");
        signinButton.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(signinButton, new Insets(18, 0, 14, 0));

        LoginController l1 = new LoginController(emailField, passwordField);
        signinButton.setOnAction(e -> l1.onLoginBtnClicked());
        passwordField.setOnAction(e -> l1.onLoginBtnClicked());

        HBox signupRow = new HBox(5);
        signupRow.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(signupRow, new Insets(0, 0, 20, 0));

        Label newPromptLabel = new Label("New traveler?");
        newPromptLabel.getStyleClass().add("new-prompt-label");

        Button createAccountBtn = new Button("Start flying.");
        createAccountBtn.getStyleClass().add("create-account-btn");
        createAccountBtn.setOnAction(e -> {
            SignUpView signUpView = new SignUpView();
            primaryStage.setScene(signUpView.getScene(primaryStage));
        });

        signupRow.getChildren().addAll(newPromptLabel, createAccountBtn);

        VBox demoBox = new VBox(8);
        demoBox.getStyleClass().add("demo-box");

        Label demoTitle = new Label("Try a demo account");
        demoTitle.getStyleClass().add("demo-title");

        HBox demoButtonsRow = new HBox(8);
        demoButtonsRow.setAlignment(Pos.CENTER_LEFT);

        Button adminBtn = new Button("Admin");
        adminBtn.getStyleClass().add("demo-btn");
        adminBtn.setOnAction(e -> {

            // AdminOverview admin = new AdminOverview();
            // primaryStage.setScene(admin.getScene(primaryStage));
        });

        Button passengerBtn = new Button("Passenger");
        passengerBtn.getStyleClass().add("demo-btn");
        passengerBtn.setOnAction(e -> {

            // PassengerOverview pass = new PassengerOverview();
            // primaryStage.setScene(pass.getScene(primaryStage));
        });

        Button frequentFlyerBtn = new Button("Frequent flyer");
        frequentFlyerBtn.getStyleClass().add("demo-btn");
        frequentFlyerBtn.setOnAction(e -> {

            // FrequentFlyerPassengerOverview frequent = new FrequentFlyerPassengerOverview();
            // primaryStage.setScene(frequent.getScene(primaryStage));
        });

        demoButtonsRow.getChildren().addAll(adminBtn, passengerBtn, frequentFlyerBtn);
        demoBox.getChildren().addAll(demoTitle, demoButtonsRow);

        loginPanel.getChildren().addAll(
            welcomelabel, emaillabel, emailField, passwordlabel, passwordField, signinButton, signupRow, demoBox
        );

        loginlayout.getChildren().addAll(sidePanel, loginPanel);
        mainlayout.getChildren().add(loginlayout);

        Scene loginscene = new Scene(mainlayout, 1024, 640);
        loginscene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());

        return loginscene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
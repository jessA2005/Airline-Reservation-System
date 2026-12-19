package com.airline.ui;

import com.airline.ui.controller.SignupController;
import com.airline.ui.navigation.SceneNavigator;
import com.airline.user.UserManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;

public class SignupView {

    private final SceneNavigator navigator;
    private final UserManager userManager;

    public SignupView(SceneNavigator navigator, UserManager userManager) {
        this.navigator = navigator;
        this.userManager = userManager;
    }

    public Scene getScene() {
        StackPane mainlayout = new StackPane();
        mainlayout.getStyleClass().add("mainlayout");

        HBox signuplayout = new HBox();
        signuplayout.getStyleClass().add("loginlayout");
        signuplayout.setMaxSize(820, 560);
        signuplayout.setPrefSize(820, 560);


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

        VBox signupPanel = new VBox();
        signupPanel.getStyleClass().add("loginPanel");
        HBox.setHgrow(signupPanel, Priority.ALWAYS);
        signupPanel.setAlignment(Pos.CENTER_LEFT);
        signupPanel.setPadding(new Insets(28, 45, 28, 45));

        Label welcomelabel = new Label("Create your account");
        welcomelabel.getStyleClass().add("welcomelabel");
        VBox.setMargin(welcomelabel, new Insets(0, 0, 2, 0));

        Label subtitleLabel = new Label("It takes less than a minute.");
        subtitleLabel.getStyleClass().add("signup-subtitle");
        VBox.setMargin(subtitleLabel, new Insets(0, 0, 12, 0));

        Label accountTypeLabel = new Label("Account type");
        accountTypeLabel.getStyleClass().add("field-label");
        VBox.setMargin(accountTypeLabel, new Insets(0, 0, 5, 0));

        HBox togglebox = new HBox(4);
        togglebox.getStyleClass().add("segment-box");
        togglebox.setMaxWidth(Region.USE_PREF_SIZE);

        ToggleGroup accountTypeGroup = new ToggleGroup();

        ToggleButton standardBtn = new ToggleButton("Standard");
        standardBtn.setToggleGroup(accountTypeGroup);
        standardBtn.setSelected(true);
        standardBtn.getStyleClass().add("segment-btn");

        ToggleButton frequentFlyerBtn = new ToggleButton("Frequent flyer");
        frequentFlyerBtn.setToggleGroup(accountTypeGroup);
        frequentFlyerBtn.getStyleClass().add("segment-btn");

        togglebox.getChildren().addAll(standardBtn, frequentFlyerBtn);
        VBox.setMargin(togglebox, new Insets(0, 0, 5, 0));

        Label accountDescriptionLabel = new Label("Pay standard fares.");
        accountDescriptionLabel.getStyleClass().add("signup-subtitle");
        VBox.setMargin(accountDescriptionLabel, new Insets(0, 0, 12, 0));

        accountTypeGroup.selectedToggleProperty().addListener((selectedToggleProperty, oldVal, newVal) -> {
            if (newVal == null) {
                oldVal.setSelected(true);
                return;
            }
            if (newVal == standardBtn) {
                accountDescriptionLabel.setText("Pay standard fares.");
            } else {
                accountDescriptionLabel.setText("Earn loyalty points on every flight.");
            }
        });

        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(8);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        formGrid.getColumnConstraints().addAll(col1, col2);

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full name");
        fullNameField.getStyleClass().add("input-field");

        TextField emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.getStyleClass().add("input-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("At least 6 characters");
        passwordField.getStyleClass().add("input-field");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Repeat password");
        confirmPasswordField.getStyleClass().add("input-field");

        TextField passportField = new TextField();
        passportField.setPromptText("e.g. A12345678");
        passportField.getStyleClass().add("input-field");

        TextField phoneField = new TextField();
        phoneField.setPromptText("+20 100 123 4567");
        phoneField.getStyleClass().add("input-field");

        formGrid.add(createFieldBox("Full name", fullNameField), 0, 0);
        formGrid.add(createFieldBox("Email", emailField), 1, 0);
        formGrid.add(createFieldBox("Password", passwordField), 0, 1);
        formGrid.add(createFieldBox("Confirm password", confirmPasswordField), 1, 1);
        formGrid.add(createFieldBox("Passport number", passportField), 0, 2);
        formGrid.add(createFieldBox("Phone number", phoneField), 1, 2);
        VBox.setMargin(formGrid, new Insets(0, 0, 14, 0));


        Button createAccountBtn = new Button("Create account");
        createAccountBtn.getStyleClass().add("signin-button");
        createAccountBtn.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(createAccountBtn, new Insets(0, 0, 10, 0));

        SignupController signupController = new SignupController(
                navigator,
                userManager,
                fullNameField,
                emailField,
                passwordField,
                confirmPasswordField,
                passportField,
                phoneField,
                frequentFlyerBtn);
                
        createAccountBtn.setOnAction(e -> signupController.onCreateAccountClicked());


        HBox signinRow = new HBox(5);
        signinRow.setAlignment(Pos.CENTER_LEFT);

        Label alreadyLabel = new Label("Already have an account?");
        alreadyLabel.getStyleClass().add("new-prompt-label");

        Button signInBtn = new Button("Sign in");
        signInBtn.getStyleClass().add("create-account-btn");
        signInBtn.setOnAction(e -> navigator.showLogin());

        signinRow.getChildren().addAll(alreadyLabel, signInBtn);

        signupPanel.getChildren().addAll(
            welcomelabel, subtitleLabel, accountTypeLabel, togglebox,
            accountDescriptionLabel, formGrid, createAccountBtn, signinRow
        );

        signuplayout.getChildren().addAll(sidePanel, signupPanel);
        mainlayout.getChildren().add(signuplayout);

        Scene signUpScene = new Scene(mainlayout, 1024, 640);
        signUpScene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());

        return signUpScene;
    }

    private VBox createFieldBox(String labelText, Control input) {
        VBox box = new VBox(3);
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        box.getChildren().addAll(label, input);
        return box;
    }
}

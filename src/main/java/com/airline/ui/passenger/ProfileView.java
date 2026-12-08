package com.airline.ui.passenger;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ProfileView {

    public VBox getView() {
        VBox contentPanel = new VBox(20);
        contentPanel.getStyleClass().add("contentpanel");
        contentPanel.setPadding(new Insets(30, 35, 30, 35));

        VBox headerBox = new VBox(4);
        Label titleLabel = new Label("Profile");
        titleLabel.getStyleClass().add("hello-title");

        Label subtitleLabel = new Label("Your account details.");
        subtitleLabel.getStyleClass().add("page-subtitle");

        headerBox.getChildren().addAll(titleLabel, subtitleLabel);

        VBox profileCard = new VBox(22);
        profileCard.getStyleClass().add("profile-card");
        profileCard.setMaxWidth(760);

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label("SA");
        avatar.getStyleClass().add("avatar-circle");

        VBox nameEmailBox = new VBox(4);

        HBox nameBadgeRow = new HBox(10);
        nameBadgeRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label("Sara Ahmed");
        nameLabel.getStyleClass().add("profile-name");

        Label badgeLabel = new Label("Standard Passenger");
        badgeLabel.getStyleClass().add("profile-badge");

        nameBadgeRow.getChildren().addAll(nameLabel, badgeLabel);

        Label emailLabel = new Label("sara@example.com");
        emailLabel.getStyleClass().add("profile-email");

        nameEmailBox.getChildren().addAll(nameBadgeRow, emailLabel);
        topRow.getChildren().addAll(avatar, nameEmailBox);

        Region divider1 = new Region();
        divider1.getStyleClass().add("profile-divider");

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(24);
        detailsGrid.setVgap(18);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        detailsGrid.getColumnConstraints().addAll(col1, col2);

        detailsGrid.add(createDetailItem("Full Name", "Sara Ahmed"), 0, 0);
        detailsGrid.add(createDetailItem("Email", "sara@example.com"), 1, 0);
        detailsGrid.add(createDetailItem("Passport", "A12345678"), 0, 1);
        detailsGrid.add(createDetailItem("Phone", "+20 100 123 4567"), 1, 1);
        detailsGrid.add(createDetailItem("Account Type", "Standard Passenger"), 0, 2);
        detailsGrid.add(createDetailItem("Customer ID", "#2"), 1, 2);

        Region divider2 = new Region();
        divider2.getStyleClass().add("profile-divider");

        VBox noteBox = new VBox(6);
        Label noteTitle = new Label("Membership note");
        noteTitle.getStyleClass().add("detail-label");

        Label noteText = new Label("Standard passengers pay regular fares. Frequent flyer status can be unlocked with travel history.");
        noteText.getStyleClass().add("membership-note");
        noteText.setWrapText(true);

        noteBox.getChildren().addAll(noteTitle, noteText);

        profileCard.getChildren().addAll(topRow, divider1, detailsGrid, divider2, noteBox);
        contentPanel.getChildren().addAll(headerBox, profileCard);

        return contentPanel;
    }

    private VBox createDetailItem(String labelText, String valueText) {
        VBox box = new VBox(4);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("detail-label");

        Label val = new Label(valueText);
        val.getStyleClass().add("detail-value");

        box.getChildren().addAll(lbl, val);
        return box;
    }
}
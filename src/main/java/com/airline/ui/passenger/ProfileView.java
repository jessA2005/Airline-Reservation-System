package com.airline.ui.passenger;

import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;


public class ProfileView {
    private final Passenger passenger;

    public ProfileView(Passenger passenger) {
        this.passenger = passenger;
    }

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

        String accountType = passenger instanceof FrequentFlyerPassenger
                ? "Frequent Flyer Passenger" : "Standard Passenger";
        VBox profileCard = new VBox(22);
        profileCard.getStyleClass().add("profile-card");
        profileCard.setMaxWidth(760);

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(initials(passenger.getName()));
        avatar.getStyleClass().add("avatar-circle");

        VBox nameEmailBox = new VBox(4);
        HBox nameBadgeRow = new HBox(10);
        nameBadgeRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(passenger.getName());
        nameLabel.getStyleClass().add("profile-name");

        Label badgeLabel = new Label(accountType);
        badgeLabel.getStyleClass().add("profile-badge");

        nameBadgeRow.getChildren().addAll(nameLabel, badgeLabel);

        Label emailLabel = new Label(passenger.getEmail());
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

        detailsGrid.add(createDetailItem("Full Name", passenger.getName()), 0, 0);
        detailsGrid.add(createDetailItem("Email", passenger.getEmail()), 1, 0);
        detailsGrid.add(createDetailItem("Passport", passenger.getPassportNumber()), 0, 1);
        detailsGrid.add(createDetailItem("Phone", passenger.getPhoneNumber()), 1, 1);
        detailsGrid.add(createDetailItem("Account Type", accountType), 0, 2);
        detailsGrid.add(createDetailItem("Customer ID", "#" + passenger.getUserId()), 1, 2);

        profileCard.getChildren().addAll(topRow, divider1, detailsGrid);
        contentPanel.getChildren().addAll(headerBox, profileCard);

        if (passenger instanceof FrequentFlyerPassenger flyer) {
            contentPanel.getChildren().add(createLoyaltyCard(flyer));
        } else {
            Region divider2 = new Region();
            divider2.getStyleClass().add("profile-divider");
            VBox noteBox = new VBox(6);
            Label noteTitle = new Label("Membership note");
            noteTitle.getStyleClass().add("detail-label");
            Label noteText = new Label(
                    "Standard passengers pay regular fares. Loyalty membership details are not enabled for this account.");
            noteText.getStyleClass().add("membership-note");
            noteText.setWrapText(true);
            noteBox.getChildren().addAll(noteTitle, noteText);
            profileCard.getChildren().addAll(divider2, noteBox);
        }

        return contentPanel;
    }

    private VBox createLoyaltyCard(FrequentFlyerPassenger flyer) {
        VBox card = new VBox(12);
        card.getStyleClass().add("loyalty-card");
        card.setMaxWidth(760);

        String tier = String.valueOf(flyer.getMembershipLevel()).toUpperCase(Locale.ROOT);
        int points = flyer.getLoyaltyPoints();

        Label lblTitle = new Label("Frequent flyer");
        lblTitle.getStyleClass().add("loyalty-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblTier = new Label(tier);
        lblTier.getStyleClass().add("loyalty-tier-badge");

        HBox topRow = new HBox(lblTitle, spacer, lblTier);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label lblPoints = new Label(String.format(Locale.US, "%,d", points));
        lblPoints.getStyleClass().add("loyalty-points");

        Label lblPointsSub = new Label("loyalty points");
        lblPointsSub.getStyleClass().add("loyalty-subtitle");

        VBox pointsBox = new VBox(0, lblPoints, lblPointsSub);

        String discountText;
        String nextTierText;
        double progress;

        if (tier.equals("PLATINUM")) {
            discountText = "15% off every fare";
            nextTierText = "You have reached the highest tier (Platinum)";
            progress = 1.0;
        } else if (tier.equals("GOLD")) {
            discountText = "10% off every fare";
            int remaining = Math.max(0, 5000 - points);
            nextTierText = String.format(Locale.US, "%,d points to Platinum (15%% off)", remaining);
            progress = Math.min(1.0, points / 5000.0);
        } else {
            discountText = "5% off every fare";
            int remaining = Math.max(0, 1000 - points);
            nextTierText = String.format(Locale.US, "%,d points to Gold (10%% off)", remaining);
            progress = Math.min(1.0, points / 1000.0);
        }

        Label lblBenefit = new Label(discountText);
        lblBenefit.getStyleClass().add("loyalty-benefit");

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.getStyleClass().add("loyalty-progress");
        progressBar.setMaxWidth(Double.MAX_VALUE);

        Label lblNextTier = new Label(nextTierText);
        lblNextTier.getStyleClass().add("loyalty-subtitle");

        Label lblEarn = new Label("Earn 1 point for every $10 you spend.");
        lblEarn.getStyleClass().add("loyalty-subtitle");

        card.getChildren().addAll(topRow, pointsBox, lblBenefit, progressBar, lblNextTier, lblEarn);
        return card;
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }

    private VBox createDetailItem(String labelText, String valueText) {
        VBox box = new VBox(4);
        Label label = new Label(labelText);
        label.getStyleClass().add("detail-label");
        Label value = new Label(valueText);
        value.getStyleClass().add("detail-value");
        box.getChildren().addAll(label, value);
        return box;
    }
}

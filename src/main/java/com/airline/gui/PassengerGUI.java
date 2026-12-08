package com.airline.gui;

import com.airline.booking.*;
import com.airline.flight.*;
import com.airline.ticket.*;
import com.airline.user.*;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PassengerGUI extends Application {

    private Stage primaryStage;
    private BorderPane mainLayout;

    private Passenger currentPassenger;
    private BookingManager bookingManager;
    private List<Ticket> ticketsList;

    private List<FlightListing> availableFlights;
    private Map<String, String> flightDepartureMap = new HashMap<>();
    private Map<String, String> flightAirlineMap = new HashMap<>();

    private Button searchFlightsBtn;
    private Button myBookingsBtn;
    private Button profileBtn;

    private final String INACTIVE_BTN_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #B0BEC5; -fx-font-size: 14px; " +
                    "-fx-alignment: CENTER-LEFT; -fx-padding: 10 15; -fx-background-radius: 8; -fx-cursor: hand;";

    private final String ACTIVE_BTN_STYLE =
            "-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; " +
                    "-fx-alignment: CENTER-LEFT; -fx-padding: 10 15; -fx-background-radius: 8; -fx-cursor: hand;";

    private static class FlightListing {
        Flight flight;
        String airlineName;
        LocalDate departureDate;
        String departureTime;
        String flightType;
        String visaNote;
        List<Seat> cabinSeats;

        FlightListing(Flight flight, String airlineName, LocalDate departureDate, String departureTime,
                      String flightType, String visaNote, SeatManager seatManager) {
            this.flight = flight;
            this.airlineName = airlineName;
            this.departureDate = departureDate;
            this.departureTime = departureTime;
            this.flightType = flightType;
            this.visaNote = visaNote;
            this.cabinSeats = buildAndRegisterSeats(seatManager);
        }

        private List<Seat> buildAndRegisterSeats(SeatManager seatManager) {
            List<Seat> list = new ArrayList<>();
            String[] cols4 = {"A", "C", "D", "F"};
            String[] cols6 = {"A", "B", "C", "D", "E", "F"};

            for (int r = 1; r <= 2; r++) {
                for (String c : cols4) {
                    list.add(new Seat(r + c, SeatClass.FIRST_CLASS));
                }
            }
            for (int r = 3; r <= 6; r++) {
                for (String c : cols4) {
                    Seat s = new Seat(r + c, SeatClass.BUSINESS);
                    if ((r + c).equals("3A")) s.reserve();
                    list.add(s);
                }
            }
            for (int r = 7; r <= 12; r++) {
                for (String c : cols6) {
                    list.add(new Seat(r + c, SeatClass.ECONOMY));
                }
            }

            if (seatManager != null) {
                for (Seat s : list) {
                    seatManager.addSeat(flight, s);
                }
            }
            return list;
        }

        long getAvailableSeatsCount() {
            return cabinSeats.stream().filter(Seat::isAvailable).count();
        }

        int getTotalSeatsCount() {
            return cabinSeats.size();
        }
    }

    public PassengerGUI(Passenger passenger, BookingManager bookingManager, List<Ticket> ticketsList) {
        this.currentPassenger = passenger;
        this.bookingManager = bookingManager;
        this.ticketsList = (ticketsList != null) ? ticketsList : new ArrayList<>();
        initSampleFlights();
    }

    public PassengerGUI() {
        this.currentPassenger = new FrequentFlyerPassenger(
                "Omar Hassan",
                "omar@example.com",
                "pass1234",
                "B98765432",
                "+20 111 765 4321",
                1384,
                "GOLD"
        );

        this.bookingManager = new BookingManager();
        this.ticketsList = new ArrayList<>();
        initSampleFlights();

        FlightListing initialListing = availableFlights.get(0);
        Seat seat12A = initialListing.cabinSeats.stream()
                .filter(s -> s.getSeatNumber().equals("12A"))
                .findFirst()
                .orElse(null);

        if (seat12A != null) {
            try {
                Booking sampleBooking = bookingManager.createBooking(currentPassenger, initialListing.flight, seat12A);
                bookingManager.confirmBooking(sampleBooking.getBookingId());
                ticketsList.add(new Ticket("TKT-9001", sampleBooking));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void initSampleFlights() {
        availableFlights = new ArrayList<>();
        SeatManager sm = (bookingManager != null) ? bookingManager.getSeatManager() : null;

        Airport cairo = new Airport("CAI", "Cairo International", "Cairo", "Egypt");
        Airport hurghada = new Airport("HRG", "Hurghada International", "Hurghada", "Egypt");
        Airport dubai = new Airport("DXB", "Dubai International", "Dubai", "UAE");

        Flight f1 = new DomesticFlight("NA103", 70.00, cairo, hurghada, 12.00);
        Flight f2 = new InternationalFlight(
                "GS402",
                320.00,
                cairo,
                dubai,
                45.00,
                "Visa on arrival available for most nationalities.",
                LocalDateTime.of(2026, 12, 9, 14, 20),
                LocalDateTime.of(2026, 12, 9, 18, 45)
        );

        FlightListing l1 = new FlightListing(f1, "Nile Air", LocalDate.of(2026, 12, 10), "18:15", "Domestic", null, sm);
        FlightListing l2 = new FlightListing(f2, "Gulf Skies", LocalDate.of(2026, 12, 9), "14:20", "International",
                ((InternationalFlight) f2).getVisaRequirements(), sm);

        availableFlights.add(l1);
        availableFlights.add(l2);

        for (FlightListing fl : availableFlights) {
            flightAirlineMap.put(fl.flight.getFlightId(), fl.airlineName);
            flightDepartureMap.put(fl.flight.getFlightId(),
                    fl.departureDate.format(DateTimeFormatter.ofPattern("EEE d MMM")) + ", " + fl.departureTime);
        }
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("AeroBook — Airline Reservation System");

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #F4F7FA;");

        String passengerName = extractPassengerName(currentPassenger);
        String accountType = (currentPassenger instanceof FrequentFlyerPassenger)
                ? "Frequent Flyer"
                : "Standard Passenger";

        VBox sidebar = createSidebar(passengerName, accountType);
        mainLayout.setLeft(sidebar);

        setActiveButton(searchFlightsBtn);
        mainLayout.setCenter(createSearchFlightsView());

        Scene scene = new Scene(mainLayout, 1180, 720);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ==================== 1. الشريط الجانبي (Sidebar) ====================
    private VBox createSidebar(String passengerName, String accountType) {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(240);
        sidebar.setPadding(new Insets(25, 18, 20, 18));
        sidebar.setStyle("-fx-background-color: #0F233C;");

        Label logoLabel = new Label("✈  AeroBook");
        logoLabel.setTextFill(Color.WHITE);
        logoLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        logoLabel.setPadding(new Insets(0, 0, 20, 5));

        Label menuHeader = new Label("MENU");
        menuHeader.setTextFill(Color.web("#64748B"));
        menuHeader.setFont(Font.font("System", FontWeight.BOLD, 11));
        menuHeader.setPadding(new Insets(0, 0, 5, 12));

        searchFlightsBtn = new Button("Search flights");
        myBookingsBtn = new Button("My bookings");
        profileBtn = new Button("Profile");

        searchFlightsBtn.setMaxWidth(Double.MAX_VALUE);
        myBookingsBtn.setMaxWidth(Double.MAX_VALUE);
        profileBtn.setMaxWidth(Double.MAX_VALUE);

        searchFlightsBtn.setOnAction(e -> {
            setActiveButton(searchFlightsBtn);
            mainLayout.setCenter(createSearchFlightsView());
        });

        myBookingsBtn.setOnAction(e -> {
            setActiveButton(myBookingsBtn);
            mainLayout.setCenter(createMyBookingsView());
        });

        profileBtn.setOnAction(e -> {
            setActiveButton(profileBtn);
            mainLayout.setCenter(createProfileView());
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox userCard = createUserFooterCard(passengerName, accountType);

        sidebar.getChildren().addAll(
                logoLabel, menuHeader, searchFlightsBtn, myBookingsBtn, profileBtn, spacer, userCard
        );

        return sidebar;
    }

    private VBox createUserFooterCard(String fullName, String accountType) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #162E4D; -fx-background-radius: 10; " +
                "-fx-border-color: #233E63; -fx-border-radius: 10;");

        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);

        String initials = getInitials(fullName);
        StackPane avatar = new StackPane();
        Circle circle = new Circle(18, Color.web("#38BDF8"));
        Label initialsLabel = new Label(initials);
        initialsLabel.setTextFill(Color.web("#0F233C"));
        initialsLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        avatar.getChildren().addAll(circle, initialsLabel);

        VBox nameBox = new VBox(2);
        Label nameLbl = new Label(fullName);
        nameLbl.setTextFill(Color.WHITE);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label typeLbl = new Label(accountType);
        typeLbl.setTextFill(Color.web("#94A3B8"));
        typeLbl.setFont(Font.font("System", 11));
        nameBox.getChildren().addAll(nameLbl, typeLbl);

        userInfo.getChildren().addAll(avatar, nameBox);

        Button signOutBtn = new Button("Sign out");
        signOutBtn.setMaxWidth(Double.MAX_VALUE);
        signOutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                "-fx-border-color: #334E75; -fx-border-radius: 6; -fx-padding: 6; -fx-cursor: hand;");
        signOutBtn.setOnAction(e -> System.out.println("Signed out!"));

        card.getChildren().addAll(userInfo, signOutBtn);
        return card;
    }

    // ==================== 2. صفحة SEARCH FLIGHTS ====================
    private VBox createSearchFlightsView() {
        VBox container = new VBox(22);
        container.setPadding(new Insets(35, 40, 35, 40));

        String firstName = extractPassengerName(currentPassenger).split("\\s+")[0];
        VBox header = new VBox(5);
        Label title = new Label("Hello, " + firstName);
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Search by airport or city, then choose your seat.");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#64748B"));
        header.getChildren().addAll(title, subtitle);

        VBox searchCard = new VBox(12);
        searchCard.setPadding(new Insets(20, 24, 20, 24));
        searchCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        HBox searchRow = new HBox(14);
        searchRow.setAlignment(Pos.BOTTOM_LEFT);

        ObservableList<String> airportOptions = FXCollections.observableArrayList(
                "All airports",
                "Cairo (CAI)",
                "Hurghada (HRG)",
                "Dubai (DXB)"
        );

        VBox fromBox = new VBox(6);
        Label fromLbl = new Label("From");
        fromLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        fromLbl.setTextFill(Color.web("#334155"));
        ComboBox<String> fromCombo = new ComboBox<>(airportOptions);
        fromCombo.setValue("Cairo (CAI)");
        fromCombo.setPrefWidth(210);
        fromCombo.setPrefHeight(38);
        fromCombo.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 8;");
        fromBox.getChildren().addAll(fromLbl, fromCombo);

        Button swapBtn = new Button("⇄");
        swapBtn.setPrefHeight(38);
        swapBtn.setPrefWidth(38);
        swapBtn.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-cursor: hand; -fx-font-size: 14px;");

        VBox toBox = new VBox(6);
        Label toLbl = new Label("To");
        toLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        toLbl.setTextFill(Color.web("#334155"));
        ComboBox<String> toCombo = new ComboBox<>(airportOptions);
        toCombo.setValue("All airports");
        toCombo.setPrefWidth(210);
        toCombo.setPrefHeight(38);
        toCombo.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 8;");
        toBox.getChildren().addAll(toLbl, toCombo);

        swapBtn.setOnAction(e -> {
            String f = fromCombo.getValue();
            String t = toCombo.getValue();
            fromCombo.setValue(t);
            toCombo.setValue(f);
        });

        VBox dateBox = new VBox(6);
        Label dateLbl = new Label("Departure date");
        dateLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        dateLbl.setTextFill(Color.web("#334155"));
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Any date");
        datePicker.setPrefWidth(175);
        datePicker.setPrefHeight(38);
        dateBox.getChildren().addAll(dateLbl, datePicker);

        Button searchBtn = new Button("Search flights");
        searchBtn.setPrefHeight(38);
        searchBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 13px; -fx-padding: 0 20; -fx-background-radius: 8; -fx-cursor: hand;");

        Button clearBtn = new Button("Clear");
        clearBtn.setPrefHeight(38);
        clearBtn.setStyle("-fx-background-color: white; -fx-text-fill: #334155; -fx-font-weight: bold; " +
                "-fx-font-size: 13px; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-padding: 0 18; -fx-cursor: hand;");

        searchRow.getChildren().addAll(fromBox, swapBtn, toBox, dateBox, searchBtn, clearBtn);
        searchCard.getChildren().add(searchRow);

        VBox resultsCard = new VBox(16);
        resultsCard.setPadding(new Insets(22));
        resultsCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        VBox.setVgrow(resultsCard, Priority.ALWAYS);

        HBox resultsHeader = new HBox();
        resultsHeader.setAlignment(Pos.CENTER_LEFT);
        Label resultsTitle = new Label("Available flights");
        resultsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        resultsTitle.setTextFill(Color.web("#0F172A"));

        Region rSpacer = new Region();
        HBox.setHgrow(rSpacer, Priority.ALWAYS);

        Label countLbl = new Label();
        countLbl.setFont(Font.font("System", 12));
        countLbl.setTextFill(Color.web("#64748B"));

        resultsHeader.getChildren().addAll(resultsTitle, rSpacer, countLbl);

        ObservableList<FlightListing> tableData = FXCollections.observableArrayList();
        TableView<FlightListing> table = new TableView<>(tableData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<FlightListing, String> colFlight = new TableColumn<>("Flight");
        colFlight.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().flight.getFlightId()));

        TableColumn<FlightListing, String> colAirline = new TableColumn<>("Airline");
        colAirline.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().airlineName));

        TableColumn<FlightListing, String> colRoute = new TableColumn<>("Route");
        colRoute.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().flight.getOrigin().getAirportCode() + "  →  " + d.getValue().flight.getDestination().getAirportCode()
        ));

        TableColumn<FlightListing, String> colCities = new TableColumn<>("Cities");
        colCities.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().flight.getOrigin().getCity() + " to " + d.getValue().flight.getDestination().getCity()
        ));

        DateTimeFormatter depFmt = DateTimeFormatter.ofPattern("EEE d MMM");
        TableColumn<FlightListing, String> colDep = new TableColumn<>("Departure");
        colDep.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().departureDate.format(depFmt) + ", " + d.getValue().departureTime
        ));

        TableColumn<FlightListing, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().flightType));

        TableColumn<FlightListing, String> colSeats = new TableColumn<>("Seats left");
        colSeats.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAvailableSeatsCount() + " / " + d.getValue().getTotalSeatsCount()
        ));

        TableColumn<FlightListing, String> colFare = new TableColumn<>("Fare from");
        colFare.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().flight.calculatePrice())
        ));

        TableColumn<FlightListing, Void> colAction = new TableColumn<>("");
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button selectBtn = new Button("Select seat");
            {
                selectBtn.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #1976D2; -fx-font-weight: bold; " +
                        "-fx-font-size: 12px; -fx-padding: 6 14; -fx-background-radius: 6; -fx-cursor: hand;");
                selectBtn.setOnAction(e -> {
                    FlightListing item = getTableView().getItems().get(getIndex());
                    mainLayout.setCenter(createSeatSelectionView(item));
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : selectBtn);
            }
        });

        table.getColumns().addAll(colFlight, colAirline, colRoute, colCities, colDep, colType, colSeats, colFare, colAction);

        Runnable applyFilter = () -> {
            String fromVal = fromCombo.getValue();
            String toVal = toCombo.getValue();
            LocalDate dateVal = datePicker.getValue();

            List<FlightListing> filtered = availableFlights.stream()
                    .filter(fl -> fromVal == null || fromVal.equals("All airports") ||
                            fromVal.contains(fl.flight.getOrigin().getAirportCode()))
                    .filter(fl -> toVal == null || toVal.equals("All airports") ||
                            toVal.contains(fl.flight.getDestination().getAirportCode()))
                    .filter(fl -> dateVal == null || fl.departureDate.equals(dateVal))
                    .sorted(Comparator.comparingDouble(fl -> fl.flight.calculatePrice()))
                    .toList();

            tableData.setAll(filtered);
            countLbl.setText(filtered.size() + (filtered.size() == 1 ? " flight, cheapest first" : " flights, cheapest first"));
        };

        searchBtn.setOnAction(e -> applyFilter.run());
        clearBtn.setOnAction(e -> {
            fromCombo.setValue("All airports");
            toCombo.setValue("All airports");
            datePicker.setValue(null);
            applyFilter.run();
        });

        applyFilter.run();

        resultsCard.getChildren().addAll(resultsHeader, table);
        container.getChildren().addAll(header, searchCard, resultsCard);
        return container;
    }

    // ==================== 3. شاشة اختيار المقعد (Choose your seat) ====================
    private VBox createSeatSelectionView(FlightListing listing) {
        VBox container = new VBox(18);
        container.setPadding(new Insets(28, 40, 28, 40));

        Hyperlink backLink = new Hyperlink("← Back to flights");
        backLink.setStyle("-fx-text-fill: #1976D2; -fx-font-size: 13px; -fx-border-color: transparent; -fx-padding: 0;");
        backLink.setOnAction(e -> mainLayout.setCenter(createSearchFlightsView()));

        VBox header = new VBox(4);
        Label title = new Label("Choose your seat");
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#0F172A"));

        DateTimeFormatter subFmt = DateTimeFormatter.ofPattern("EEE d MMM");
        Label subtitle = new Label(String.format("%s · %s · %s to %s · %s, %s",
                listing.flight.getFlightId(),
                listing.airlineName,
                listing.flight.getOrigin().getCity(),
                listing.flight.getDestination().getCity(),
                listing.departureDate.format(subFmt),
                listing.departureTime
        ));
        subtitle.setFont(Font.font("System", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        header.getChildren().addAll(title, subtitle);

        HBox contentRow = new HBox(24);
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        VBox cabinCard = new VBox(16);
        cabinCard.setPadding(new Insets(22));
        cabinCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        HBox.setHgrow(cabinCard, Priority.ALWAYS);

        HBox cabinHeader = new HBox(14);
        cabinHeader.setAlignment(Pos.CENTER_LEFT);
        Label cabinTitle = new Label("Cabin");
        cabinTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        cabinTitle.setTextFill(Color.web("#0F172A"));

        Region cSpacer = new Region();
        HBox.setHgrow(cSpacer, Priority.ALWAYS);

        cabinHeader.getChildren().addAll(
                cabinTitle, cSpacer,
                createLegendItem("#F3E8FF", "#C084FC", "First"),
                createLegendItem("#E0F2FE", "#38BDF8", "Business"),
                createLegendItem("#DCFCE7", "#4ADE80", "Economy"),
                createLegendItem("#E2E8F0", "#CBD5E1", "Taken"),
                createLegendItem("#1976D2", "#1976D2", "Selected")
        );

        Map<String, Seat> seatMap = new HashMap<>();
        for (Seat s : listing.cabinSeats) {
            seatMap.put(s.getSeatNumber(), s);
        }

        double baseFare = listing.flight.calculatePrice();
        double firstPrice = baseFare * SeatClass.FIRST_CLASS.getPriceMultiplier();
        double businessPrice = baseFare * SeatClass.BUSINESS.getPriceMultiplier();
        double economyPrice = baseFare * SeatClass.ECONOMY.getPriceMultiplier();

        final Seat[] selectedSeatHolder = {null};
        final Button[] selectedBtnHolder = {null};

        Label sumSeatVal = new Label("—");
        sumSeatVal.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sumCabinVal = new Label("—");
        sumCabinVal.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sumFareVal = new Label("$0.00");
        sumFareVal.setFont(Font.font("System", FontWeight.BOLD, 13));
        Label sumTotalVal = new Label("$0.00");
        sumTotalVal.setFont(Font.font("System", FontWeight.BOLD, 22));
        sumTotalVal.setTextFill(Color.web("#0F172A"));

        Button continueBtn = new Button("Continue to payment");
        continueBtn.setDisable(true);
        continueBtn.setMaxWidth(Double.MAX_VALUE);
        continueBtn.setPrefHeight(42);
        continueBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand;");

        VBox mapBody = new VBox(14);
        mapBody.setAlignment(Pos.TOP_CENTER);
        mapBody.setPadding(new Insets(10, 0, 10, 0));

        HBox colLetters = new HBox(10);
        colLetters.setAlignment(Pos.CENTER);
        for (String colChar : new String[]{"A", "B", "C", "", "D", "E", "F"}) {
            Label l = new Label(colChar);
            l.setPrefWidth(colChar.isEmpty() ? 28 : 42);
            l.setAlignment(Pos.CENTER);
            l.setFont(Font.font("System", FontWeight.BOLD, 11));
            l.setTextFill(Color.web("#64748B"));
            colLetters.getChildren().add(l);
        }
        mapBody.getChildren().add(colLetters);

        mapBody.getChildren().add(createSectionLabel(String.format("First Class  ·  $%.2f", firstPrice)));
        for (int r = 1; r <= 2; r++) {
            mapBody.getChildren().add(createSeatRow(r, new String[]{"A", "", "C", "D", "", "F"}, seatMap,
                    selectedSeatHolder, selectedBtnHolder, sumSeatVal, sumCabinVal, sumFareVal, sumTotalVal, continueBtn, baseFare));
        }

        mapBody.getChildren().add(createSectionLabel(String.format("Business  ·  $%.2f", businessPrice)));
        for (int r = 3; r <= 6; r++) {
            mapBody.getChildren().add(createSeatRow(r, new String[]{"A", "", "C", "D", "", "F"}, seatMap,
                    selectedSeatHolder, selectedBtnHolder, sumSeatVal, sumCabinVal, sumFareVal, sumTotalVal, continueBtn, baseFare));
        }

        mapBody.getChildren().add(createSectionLabel(String.format("Economy  ·  $%.2f", economyPrice)));
        for (int r = 7; r <= 10; r++) {
            mapBody.getChildren().add(createSeatRow(r, new String[]{"A", "B", "C", "D", "E", "F"}, seatMap,
                    selectedSeatHolder, selectedBtnHolder, sumSeatVal, sumCabinVal, sumFareVal, sumTotalVal, continueBtn, baseFare));
        }

        ScrollPane mapScroll = new ScrollPane(mapBody);
        mapScroll.setFitToWidth(true);
        mapScroll.setStyle("-fx-background-color: transparent; -fx-background: white;");
        VBox.setVgrow(mapScroll, Priority.ALWAYS);

        cabinCard.getChildren().addAll(cabinHeader, mapScroll);

        VBox summaryCard = new VBox(16);
        summaryCard.setPrefWidth(320);
        summaryCard.setPadding(new Insets(22));
        summaryCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        Label sumTitle = new Label("Trip summary");
        sumTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        sumTitle.setTextFill(Color.web("#0F172A"));

        Label sumRoute = new Label(listing.flight.getOrigin().getAirportCode() + "  →  " + listing.flight.getDestination().getAirportCode());
        sumRoute.setFont(Font.font("System", FontWeight.BOLD, 22));
        sumRoute.setTextFill(Color.web("#0F172A"));

        DateTimeFormatter fullDateFmt = DateTimeFormatter.ofPattern("EEE, d MMM yyyy");
        Label sumMeta = new Label(String.format("%s · %s · %s",
                listing.departureDate.format(fullDateFmt),
                listing.departureTime,
                listing.flightType
        ));
        sumMeta.setFont(Font.font("System", 12));
        sumMeta.setTextFill(Color.web("#64748B"));

        VBox detailsLines = new VBox(10);
        detailsLines.setPadding(new Insets(8, 0, 8, 0));
        detailsLines.getChildren().addAll(
                createSummaryRow("Seat", sumSeatVal),
                createSummaryRow("Cabin", sumCabinVal),
                createSummaryRow("Fare incl. taxes", sumFareVal)
        );

        Separator sep = new Separator();

        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label totalLbl = new Label("Total");
        totalLbl.setFont(Font.font("System", FontWeight.BOLD, 14));
        Region tSpacer = new Region();
        HBox.setHgrow(tSpacer, Priority.ALWAYS);
        totalRow.getChildren().addAll(totalLbl, tSpacer, sumTotalVal);

        continueBtn.setOnAction(e -> {
            if (selectedSeatHolder[0] != null) {
                double finalPrice = computeSeatPrice(baseFare, selectedSeatHolder[0].getSeatClass());
                showPaymentConfirmationPopup(listing, selectedSeatHolder[0], finalPrice);
            }
        });

        summaryCard.getChildren().addAll(sumTitle, sumRoute, sumMeta, detailsLines, sep, totalRow, continueBtn);

        if (listing.visaNote != null && !listing.visaNote.isEmpty()) {
            Label visaBox = new Label(listing.visaNote);
            visaBox.setWrapText(true);
            visaBox.setMaxWidth(Double.MAX_VALUE);
            visaBox.setPadding(new Insets(12));
            visaBox.setStyle("-fx-background-color: #FEFCE8; -fx-text-fill: #854D0E; -fx-font-size: 12px; " +
                    "-fx-border-color: #FEF08A; -fx-border-radius: 8; -fx-background-radius: 8;");
            summaryCard.getChildren().add(visaBox);
        }

        contentRow.getChildren().addAll(cabinCard, summaryCard);
        container.getChildren().addAll(backLink, header, contentRow);
        return container;
    }

    private HBox createSeatRow(int rowNum, String[] pattern, Map<String, Seat> seatMap,
                               Seat[] selectedSeatHolder, Button[] selectedBtnHolder,
                               Label sumSeatVal, Label sumCabinVal, Label sumFareVal, Label sumTotalVal,
                               Button continueBtn, double baseFare) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);

        for (int i = 0; i < pattern.length; i++) {
            if (i == 3) {
                Label rowLbl = new Label(String.valueOf(rowNum));
                rowLbl.setPrefWidth(28);
                rowLbl.setAlignment(Pos.CENTER);
                rowLbl.setFont(Font.font("System", FontWeight.BOLD, 11));
                rowLbl.setTextFill(Color.web("#64748B"));
                row.getChildren().add(rowLbl);
            }

            String col = pattern[i];
            if (col.isEmpty()) {
                Region emptySlot = new Region();
                emptySlot.setPrefSize(42, 36);
                row.getChildren().add(emptySlot);
                continue;
            }

            String seatId = rowNum + col;
            Seat seat = seatMap.get(seatId);
            Button btn = new Button(col);
            btn.setPrefSize(42, 36);

            if (seat == null || !seat.isAvailable()) {
                btn.setDisable(true);
                btn.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #94A3B8; -fx-font-weight: bold; -fx-background-radius: 7;");
            } else {
                String defaultStyle = getSeatDefaultStyle(seat.getSeatClass());
                btn.setStyle(defaultStyle);

                btn.setOnAction(e -> {
                    if (selectedBtnHolder[0] != null && selectedSeatHolder[0] != null) {
                        selectedBtnHolder[0].setStyle(getSeatDefaultStyle(selectedSeatHolder[0].getSeatClass()));
                    }
                    btn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-cursor: hand;");
                    selectedSeatHolder[0] = seat;
                    selectedBtnHolder[0] = btn;

                    double price = computeSeatPrice(baseFare, seat.getSeatClass());
                    String mult = switch (seat.getSeatClass()) {
                        case FIRST_CLASS -> "First (×2.50)";
                        case BUSINESS -> "Business (×1.75)";
                        default -> "Economy (×1.00)";
                    };

                    sumSeatVal.setText(seat.getSeatNumber());
                    sumCabinVal.setText(mult);
                    sumFareVal.setText(String.format("$%.2f", price));
                    sumTotalVal.setText(String.format("$%.2f", price));
                    continueBtn.setDisable(false);
                });
            }

            row.getChildren().add(btn);
        }
        return row;
    }

    private String getSeatDefaultStyle(SeatClass sc) {
        return switch (sc) {
            case FIRST_CLASS -> "-fx-background-color: #FAF5FF; -fx-text-fill: #6B21A8; -fx-border-color: #D8B4FE; -fx-border-radius: 7; -fx-background-radius: 7; -fx-font-weight: bold; -fx-cursor: hand;";
            case BUSINESS -> "-fx-background-color: #F0F9FF; -fx-text-fill: #0369A1; -fx-border-color: #7DD3FC; -fx-border-radius: 7; -fx-background-radius: 7; -fx-font-weight: bold; -fx-cursor: hand;";
            default -> "-fx-background-color: #F0FDF4; -fx-text-fill: #15803D; -fx-border-color: #86EFAC; -fx-border-radius: 7; -fx-background-radius: 7; -fx-font-weight: bold; -fx-cursor: hand;";
        };
    }

    private double computeSeatPrice(double baseFare, SeatClass sc) {
        double raw = baseFare * sc.getPriceMultiplier();
        if (currentPassenger instanceof FrequentFlyerPassenger ff) {
            double discount = switch (ff.getMembershipLevel().toUpperCase()) {
                case "PLATINUM" -> 0.15;
                case "GOLD" -> 0.10;
                default -> 0.05;
            };
            return raw * (1.0 - discount);
        }
        return raw;
    }

    private void showPaymentConfirmationPopup(FlightListing listing, Seat seat, double finalAmount) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(primaryStage);
        popup.setTitle("Confirm & Pay");

        VBox root = new VBox(16);
        root.setPadding(new Insets(25));
        root.setPrefWidth(420);
        root.setStyle("-fx-background-color: white;");

        Label title = new Label("Complete your booking");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#0F172A"));

        Label info = new Label(String.format(
                "Flight %s (%s → %s) · Seat %s\nTotal to charge: $%.2f on Credit card •••• 1111",
                listing.flight.getFlightId(),
                listing.flight.getOrigin().getAirportCode(),
                listing.flight.getDestination().getAirportCode(),
                seat.getSeatNumber(),
                finalAmount
        ));
        info.setWrapText(true);
        info.setFont(Font.font("System", 13));
        info.setTextFill(Color.web("#475569"));
        info.setLineSpacing(4);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(8, 0, 0, 0));

        Button payBtn = new Button(String.format("Pay $%.2f", finalAmount));
        payBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-padding: 9 20; -fx-background-radius: 6; -fx-cursor: hand;");
        payBtn.setOnAction(e -> {
            try {
                Booking newBooking = bookingManager.createBooking(currentPassenger, listing.flight, seat);
                bookingManager.confirmBooking(newBooking.getBookingId());

                String ticketCode = "TKT-" + (9001 + ticketsList.size());
                ticketsList.add(new Ticket(ticketCode, newBooking));
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                alert.showAndWait();
            }
            popup.close();
            setActiveButton(myBookingsBtn);
            mainLayout.setCenter(createMyBookingsView());
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #0F172A; -fx-font-weight: bold; " +
                "-fx-padding: 9 18; -fx-background-radius: 6; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> popup.close());

        btnRow.getChildren().addAll(cancelBtn, payBtn);
        root.getChildren().addAll(title, info, btnRow);

        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private HBox createLegendItem(String bgHex, String borderHex, String text) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER_LEFT);
        Region box = new Region();
        box.setPrefSize(14, 14);
        box.setStyle("-fx-background-color: " + bgHex + "; -fx-border-color: " + borderHex + "; -fx-border-radius: 4; -fx-background-radius: 4;");
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", 12));
        lbl.setTextFill(Color.web("#475569"));
        item.getChildren().addAll(box, lbl);
        return item;
    }

    private Label createSectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        lbl.setTextFill(Color.web("#334155"));
        lbl.setPadding(new Insets(6, 0, 2, 0));
        return lbl;
    }

    private HBox createSummaryRow(String key, Label valLabel) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label k = new Label(key);
        k.setFont(Font.font("System", 13));
        k.setTextFill(Color.web("#64748B"));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().addAll(k, sp, valLabel);
        return row;
    }

    // ==================== 4. صفحة MY BOOKINGS ====================
    private VBox createMyBookingsView() {
        VBox container = new VBox(22);
        container.setPadding(new Insets(35, 40, 35, 40));

        HBox topHeader = new HBox();
        topHeader.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label title = new Label("My bookings");
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("View tickets or cancel a trip for a full refund.");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button bookFlightBtn = new Button("Book a flight");
        bookFlightBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 13px; -fx-padding: 10 18; -fx-background-radius: 8; -fx-cursor: hand;");
        bookFlightBtn.setOnAction(e -> {
            setActiveButton(searchFlightsBtn);
            mainLayout.setCenter(createSearchFlightsView());
        });

        topHeader.getChildren().addAll(titleBox, headerSpacer, bookFlightBtn);

        ObservableList<Booking> myBookings = FXCollections.observableArrayList(
                bookingManager.getBookingsForPassenger(currentPassenger)
        );

        long activeCount = myBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.PENDING)
                .count();
        long cancelledCount = myBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED)
                .count();
        double totalSpent = myBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        HBox statsRow = new HBox(20);
        VBox activeCard = createStatCard("ACTIVE BOOKINGS", String.valueOf(activeCount));
        VBox cancelledCard = createStatCard("CANCELLED", String.valueOf(cancelledCount));
        VBox spentCard = createStatCard("TOTAL SPENT", String.format("$%.2f", totalSpent));

        HBox.setHgrow(activeCard, Priority.ALWAYS);
        HBox.setHgrow(cancelledCard, Priority.ALWAYS);
        HBox.setHgrow(spentCard, Priority.ALWAYS);
        statsRow.getChildren().addAll(activeCard, cancelledCard, spentCard);

        VBox tableCard = new VBox(16);
        tableCard.setPadding(new Insets(22));
        tableCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox cardHeader = new HBox(10);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        Label tableTitle = new Label("Your trips");
        tableTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        tableTitle.setTextFill(Color.web("#0F172A"));

        Region tableSpacer = new Region();
        HBox.setHgrow(tableSpacer, Priority.ALWAYS);

        Button viewTicketBtn = new Button("View ticket");
        viewTicketBtn.setStyle("-fx-background-color: white; -fx-text-fill: #334155; -fx-font-weight: bold; " +
                "-fx-font-size: 12px; -fx-border-color: #CBD5E1; -fx-border-radius: 6; " +
                "-fx-padding: 7 14; -fx-cursor: hand;");

        Button cancelBookingBtn = new Button("Cancel booking");
        cancelBookingBtn.setStyle("-fx-background-color: #FEF2F2; -fx-text-fill: #DC2626; -fx-font-weight: bold; " +
                "-fx-font-size: 12px; -fx-border-color: #FECACA; -fx-border-radius: 6; " +
                "-fx-padding: 7 14; -fx-cursor: hand;");

        cardHeader.getChildren().addAll(tableTitle, tableSpacer, viewTicketBtn, cancelBookingBtn);

        TableView<Booking> table = new TableView<>(myBookings);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Booking, String> colBooking = new TableColumn<>("Booking");
        colBooking.setCellValueFactory(d -> new SimpleStringProperty(formatShortId(d.getValue().getBookingId())));

        TableColumn<Booking, String> colFlight = new TableColumn<>("Flight");
        colFlight.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFlight().getFlightId()));

        TableColumn<Booking, String> colRoute = new TableColumn<>("Route");
        colRoute.setCellValueFactory(d -> {
            Flight f = d.getValue().getFlight();
            return new SimpleStringProperty(f.getOrigin().getAirportCode() + "  →  " + f.getDestination().getAirportCode());
        });

        TableColumn<Booking, String> colDeparture = new TableColumn<>("Departure");
        colDeparture.setCellValueFactory(d -> new SimpleStringProperty(
                flightDepartureMap.getOrDefault(d.getValue().getFlight().getFlightId(), "Thu 10 Dec, 18:15")
        ));

        TableColumn<Booking, String> colSeat = new TableColumn<>("Seat");
        colSeat.setCellValueFactory(d -> {
            Seat s = d.getValue().getSeat();
            return new SimpleStringProperty(s.getSeatNumber() + " · " + formatSeatClass(s.getSeatClass()));
        });

        TableColumn<Booking, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%.2f", d.getValue().getTotalAmount())));

        TableColumn<Booking, String> colStatus = new TableColumn<>("Booking");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(formatEnum(d.getValue().getStatus().name())));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(status);
                    if (status.equalsIgnoreCase("Confirmed")) {
                        badge.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
                    } else if (status.equalsIgnoreCase("Cancelled")) {
                        badge.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
                    } else {
                        badge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
                    }
                    setGraphic(badge);
                }
            }
        });

        TableColumn<Booking, String> colPayment = new TableColumn<>("Payment");
        colPayment.setCellValueFactory(d -> {
            BookingStatus st = d.getValue().getStatus();
            String payText = (st == BookingStatus.CONFIRMED) ? "Successful"
                    : (st == BookingStatus.CANCELLED) ? "Refunded" : "Pending";
            return new SimpleStringProperty(payText);
        });
        colPayment.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String payStatus, boolean empty) {
                super.updateItem(payStatus, empty);
                if (empty || payStatus == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(payStatus);
                    if (payStatus.equalsIgnoreCase("Successful")) {
                        badge.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
                    } else {
                        badge.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #475569; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
                    }
                    setGraphic(badge);
                }
            }
        });

        table.getColumns().addAll(colBooking, colFlight, colRoute, colDeparture, colSeat, colTotal, colStatus, colPayment);

        if (!myBookings.isEmpty()) {
            table.getSelectionModel().selectFirst();
        }

        viewTicketBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showTicketPopup(selected);
            }
        });

        cancelBookingBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getStatus() != BookingStatus.CANCELLED) {
                showCancelPopup(selected);
            }
        });

        tableCard.getChildren().addAll(cardHeader, table);
        container.getChildren().addAll(topHeader, statsRow, tableCard);
        return container;
    }

    private VBox createStatCard(String labelText, String valueText) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18, 22, 18, 22));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 11));
        lbl.setTextFill(Color.web("#64748B"));

        Label val = new Label(valueText);
        val.setFont(Font.font("System", FontWeight.BOLD, 24));
        val.setTextFill(Color.web("#0F172A"));

        card.getChildren().addAll(lbl, val);
        return card;
    }

    private void showTicketPopup(Booking booking) {
        Ticket ticket = findTicketForBooking(booking);
        String ticketIdText = (ticket != null) ? ticket.getTicketId() : "TKT-" + formatShortId(booking.getBookingId());
        boolean isValid = (ticket != null)
                ? ticket.getStatus() == TicketStatus.VALID
                : booking.getStatus() == BookingStatus.CONFIRMED;

        Flight flight = booking.getFlight();
        Seat seat = booking.getSeat();

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(primaryStage);
        popup.setTitle("Ticket " + ticketIdText);

        VBox root = new VBox();
        root.setPrefWidth(540);
        root.setStyle("-fx-background-color: white;");

        HBox topBanner = new HBox();
        topBanner.setPadding(new Insets(20, 25, 20, 25));
        topBanner.setAlignment(Pos.CENTER_LEFT);
        topBanner.setStyle("-fx-background-color: #163A6B;");

        VBox airlineBox = new VBox(3);
        Label bpLbl = new Label("BOARDING PASS");
        bpLbl.setTextFill(Color.web("#93C5FD"));
        bpLbl.setFont(Font.font("System", FontWeight.BOLD, 10));

        Label airlineLbl = new Label(flightAirlineMap.getOrDefault(flight.getFlightId(), "Nile Air"));
        airlineLbl.setTextFill(Color.WHITE);
        airlineLbl.setFont(Font.font("System", FontWeight.BOLD, 18));
        airlineBox.getChildren().addAll(bpLbl, airlineLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label validBadge = new Label(isValid ? "Valid" : "Cancelled");
        validBadge.setStyle(isValid
                ? "-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 12; -fx-background-radius: 12;"
                : "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 12; -fx-background-radius: 12;");

        topBanner.getChildren().addAll(airlineBox, spacer, validBadge);

        VBox body = new VBox(20);
        body.setPadding(new Insets(25));

        HBox routeRow = new HBox();
        routeRow.setAlignment(Pos.CENTER);

        VBox originBox = new VBox(2);
        Label originCode = new Label(flight.getOrigin().getAirportCode());
        originCode.setFont(Font.font("System", FontWeight.BOLD, 28));
        originCode.setTextFill(Color.web("#0F172A"));
        Label originCity = new Label(flight.getOrigin().getCity());
        originCity.setFont(Font.font("System", 12));
        originCity.setTextFill(Color.web("#64748B"));
        originBox.getChildren().addAll(originCode, originCity);

        Region r1 = new Region();
        HBox.setHgrow(r1, Priority.ALWAYS);
        Label planeIcon = new Label("✈");
        planeIcon.setFont(Font.font("System", 22));
        planeIcon.setTextFill(Color.web("#1976D2"));
        Region r2 = new Region();
        HBox.setHgrow(r2, Priority.ALWAYS);

        VBox destBox = new VBox(2);
        destBox.setAlignment(Pos.CENTER_RIGHT);
        Label destCode = new Label(flight.getDestination().getAirportCode());
        destCode.setFont(Font.font("System", FontWeight.BOLD, 28));
        destCode.setTextFill(Color.web("#0F172A"));
        Label destCity = new Label(flight.getDestination().getCity());
        destCity.setFont(Font.font("System", 12));
        destCity.setTextFill(Color.web("#64748B"));
        destBox.getChildren().addAll(destCode, destCity);

        routeRow.getChildren().addAll(originBox, r1, planeIcon, r2, destBox);

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(55);
        infoGrid.setVgap(16);
        infoGrid.add(createFieldBox("PASSENGER", extractPassengerName(currentPassenger)), 0, 0);
        infoGrid.add(createFieldBox("FLIGHT", flight.getFlightId()), 1, 0);
        infoGrid.add(createFieldBox("SEAT", seat.getSeatNumber()), 2, 0);
        infoGrid.add(createFieldBox("DATE", "Thu, 10 Dec 2026"), 0, 1);
        infoGrid.add(createFieldBox("DEPARTS", "18:15"), 1, 1);
        infoGrid.add(createFieldBox("CLASS", formatSeatClass(seat.getSeatClass())), 2, 1);

        Separator sep = new Separator();

        GridPane payGrid = new GridPane();
        payGrid.setHgap(55);
        payGrid.setVgap(16);
        payGrid.add(createFieldBox("TICKET", ticketIdText), 0, 0);
        payGrid.add(createFieldBox("BOOKING", formatShortId(booking.getBookingId())), 1, 0);
        payGrid.add(createFieldBox("PAID", String.format("$%.2f", booking.getTotalAmount())), 2, 0);
        payGrid.add(createFieldBox("PAYMENT", "Credit card •••• 1111"), 0, 1);

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        Button doneBtn = new Button("Done");
        doneBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-padding: 8 22; -fx-background-radius: 6; -fx-cursor: hand;");
        doneBtn.setOnAction(e -> popup.close());
        footer.getChildren().add(doneBtn);

        body.getChildren().addAll(routeRow, infoGrid, sep, payGrid, footer);
        root.getChildren().addAll(topBanner, body);

        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    private void showCancelPopup(Booking booking) {
        String shortId = formatShortId(booking.getBookingId());

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(primaryStage);
        popup.setTitle("Cancel booking " + shortId + "?");

        VBox root = new VBox(18);
        root.setPadding(new Insets(25));
        root.setPrefWidth(430);
        root.setStyle("-fx-background-color: white;");

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label("Cancel booking " + shortId + "?");
        titleLbl.setFont(Font.font("System", FontWeight.BOLD, 17));
        titleLbl.setTextFill(Color.web("#0F172A"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane qIcon = new StackPane();
        Circle qCircle = new Circle(15, Color.web("#1976D2"));
        Label qMark = new Label("?");
        qMark.setTextFill(Color.WHITE);
        qMark.setFont(Font.font("System", FontWeight.BOLD, 15));
        qIcon.getChildren().addAll(qCircle, qMark);

        titleRow.getChildren().addAll(titleLbl, spacer, qIcon);

        Label msgLbl = new Label(String.format(
                "Seat %s on flight %s will be released and $%.2f refunded to Credit card •••• 1111.",
                booking.getSeat().getSeatNumber(),
                booking.getFlight().getFlightId(),
                booking.getTotalAmount()
        ));
        msgLbl.setWrapText(true);
        msgLbl.setFont(Font.font("System", 13));
        msgLbl.setTextFill(Color.web("#475569"));
        msgLbl.setLineSpacing(3);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(8, 0, 0, 0));

        Button confirmCancelBtn = new Button("Cancel booking");
        confirmCancelBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-padding: 8 18; -fx-background-radius: 6; -fx-cursor: hand;");
        confirmCancelBtn.setOnAction(e -> {
            try {
                bookingManager.cancelBooking(booking.getBookingId());
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            Ticket ticket = findTicketForBooking(booking);
            if (ticket != null && ticket.getStatus() == TicketStatus.VALID) {
                ticket.cancelTicket();
            }

            popup.close();
            mainLayout.setCenter(createMyBookingsView());
        });

        Button keepBtn = new Button("Keep it");
        keepBtn.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #0F172A; -fx-font-weight: bold; " +
                "-fx-padding: 8 18; -fx-background-radius: 6; -fx-cursor: hand;");
        keepBtn.setOnAction(e -> popup.close());

        btnRow.getChildren().addAll(confirmCancelBtn, keepBtn);
        root.getChildren().addAll(titleRow, msgLbl, btnRow);

        popup.setScene(new Scene(root));
        popup.showAndWait();
    }

    // ==================== 5. صفحة PROFILE ====================
    private VBox createProfileView() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(35, 40, 35, 40));

        VBox header = new VBox(5);
        Label title = new Label("Profile");
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Your account and membership details.");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#64748B"));
        header.getChildren().addAll(title, subtitle);

        HBox cardsRow = new HBox(25);
        cardsRow.setAlignment(Pos.TOP_LEFT);

        VBox detailsCard = createPersonalDetailsCard();
        HBox.setHgrow(detailsCard, Priority.ALWAYS);

        VBox membershipCard;
        if (currentPassenger instanceof FrequentFlyerPassenger ff) {
            membershipCard = createFrequentFlyerCard(ff);
        } else {
            membershipCard = createStandardMembershipCard();
        }

        cardsRow.getChildren().addAll(detailsCard, membershipCard);
        container.getChildren().addAll(header, cardsRow);
        return container;
    }

    private VBox createPersonalDetailsCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(25));
        card.setPrefWidth(480);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        Label cardTitle = new Label("Personal details");
        cardTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        cardTitle.setTextFill(Color.web("#0F172A"));

        GridPane grid = new GridPane();
        grid.setHgap(60);
        grid.setVgap(20);

        String typeText = (currentPassenger instanceof FrequentFlyerPassenger)
                ? "Frequent Flyer"
                : "Standard Passenger";

        grid.add(createFieldBox("FULL NAME", extractPassengerName(currentPassenger)), 0, 0);
        grid.add(createFieldBox("EMAIL", currentPassenger.getemail()), 1, 0);
        grid.add(createFieldBox("PASSPORT", currentPassenger.getPassportNumber()), 0, 1);
        grid.add(createFieldBox("PHONE", currentPassenger.getPhoneNumber()), 1, 1);
        grid.add(createFieldBox("ACCOUNT TYPE", typeText), 0, 2);
        grid.add(createFieldBox("CUSTOMER ID", "#" + currentPassenger.getUserId()), 1, 2);

        card.getChildren().addAll(cardTitle, grid);
        return card;
    }

    private VBox createStandardMembershipCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(25));
        card.setPrefWidth(340);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");

        Label cardTitle = new Label("Membership");
        cardTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        cardTitle.setTextFill(Color.web("#0F172A"));

        Label desc = new Label("Standard passengers pay regular fares. Frequent flyers get 5–15% off every fare and earn points on each trip.");
        desc.setWrapText(true);
        desc.setFont(Font.font("System", 13));
        desc.setTextFill(Color.web("#64748B"));
        desc.setLineSpacing(3);

        card.getChildren().addAll(cardTitle, desc);
        return card;
    }

    private VBox createFrequentFlyerCard(FrequentFlyerPassenger ff) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(25));
        card.setPrefWidth(340);
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, #0D3B7A, #1565C0); " +
                "-fx-background-radius: 12;");

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label cardTitle = new Label("Frequent flyer");
        cardTitle.setTextFill(Color.web("#E2E8F0"));
        cardTitle.setFont(Font.font("System", FontWeight.BOLD, 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(ff.getMembershipLevel().toUpperCase());
        badge.setStyle("-fx-background-color: #FDE68A; -fx-text-fill: #78350F; " +
                "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 10; -fx-background-radius: 12;");
        topRow.getChildren().addAll(cardTitle, spacer, badge);

        int points = ff.getLoyaltyPoints();
        Label pointsLbl = new Label(String.format("%,d", points));
        pointsLbl.setTextFill(Color.WHITE);
        pointsLbl.setFont(Font.font("System", FontWeight.BOLD, 34));

        Label subPoints = new Label("loyalty points");
        subPoints.setTextFill(Color.web("#CBD5E1"));
        subPoints.setFont(Font.font("System", 12));

        String discountText = switch (ff.getMembershipLevel().toUpperCase()) {
            case "PLATINUM" -> "15% off every fare";
            case "GOLD" -> "10% off every fare";
            default -> "5% off every fare";
        };
        Label discountLbl = new Label(discountText);
        discountLbl.setTextFill(Color.WHITE);
        discountLbl.setFont(Font.font("System", FontWeight.BOLD, 13));
        discountLbl.setPadding(new Insets(6, 0, 4, 0));

        ProgressBar progressBar = new ProgressBar(Math.min(points / 5000.0, 1.0));
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(7);
        progressBar.setStyle("-fx-accent: #38BDF8; -fx-control-inner-background: rgba(255,255,255,0.2);");

        int remaining = Math.max(0, 5000 - points);
        Label nextTierLbl = new Label(String.format("%,d points to Platinum (15%% off)", remaining));
        nextTierLbl.setTextFill(Color.web("#CBD5E1"));
        nextTierLbl.setFont(Font.font("System", 12));

        Label ruleLbl = new Label("Earn 1 point for every $10 you spend.");
        ruleLbl.setTextFill(Color.web("#CBD5E1"));
        ruleLbl.setFont(Font.font("System", 12));

        card.getChildren().addAll(topRow, pointsLbl, subPoints, discountLbl, progressBar, nextTierLbl, ruleLbl);
        return card;
    }

    // ==================== أدوات مساعدة مشتركة ====================
    private String extractPassengerName(Passenger p) {
        if (p == null) return "Passenger";
        String profile = p.getProfile();
        if (profile != null) {
            for (String line : profile.split("\n")) {
                if (line.startsWith("-Name:")) {
                    return line.replace("-Name:", "").trim();
                }
            }
        }
        return "Passenger";
    }

    private String formatSeatClass(SeatClass sc) {
        if (sc == null) return "Economy";
        return switch (sc) {
            case FIRST_CLASS -> "First Class";
            case BUSINESS -> "Business";
            default -> "Economy";
        };
    }

    private Ticket findTicketForBooking(Booking booking) {
        if (ticketsList == null) return null;
        for (Ticket t : ticketsList) {
            if (t.getBooking() != null && t.getBooking().getBookingId().equals(booking.getBookingId())) {
                return t;
            }
        }
        return null;
    }

    private String formatShortId(String uuid) {
        if (uuid == null) return "BK-0000";
        return uuid.length() > 8 ? "BK-" + uuid.substring(0, 4).toUpperCase() : uuid;
    }

    private String formatEnum(String enumName) {
        if (enumName == null || enumName.isEmpty()) return "";
        String lower = enumName.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private VBox createFieldBox(String labelText, String valueText) {
        VBox box = new VBox(4);
        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 10));
        lbl.setTextFill(Color.web("#94A3B8"));

        Label val = new Label(valueText);
        val.setFont(Font.font("System", FontWeight.BOLD, 14));
        val.setTextFill(Color.web("#0F172A"));

        box.getChildren().addAll(lbl, val);
        return box;
    }

    private void setActiveButton(Button activeBtn) {
        searchFlightsBtn.setStyle(INACTIVE_BTN_STYLE);
        myBookingsBtn.setStyle(INACTIVE_BTN_STYLE);
        profileBtn.setStyle(INACTIVE_BTN_STYLE);

        activeBtn.setStyle(ACTIVE_BTN_STYLE);
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
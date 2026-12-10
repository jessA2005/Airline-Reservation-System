package com.airline;

import com.airline.ui.LoginView;
import com.airline.system.AirlineSystem;
import com.airline.booking.Seat;
import com.airline.booking.SeatClass;
import com.airline.user.Admin;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.StandardPassenger;
import com.airline.user.UserManager;
import com.airline.flight.Airport;
import com.airline.flight.DomesticFlight;
import com.airline.flight.Flight;
import com.airline.flight.InternationalFlight;
import java.time.LocalDate;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Seed demo users before the login controller reads the shared UserManager.
        seedDemoAccounts(AirlineSystem.getInstance().getUserManager());
        seedDemoFlights();
        LoginView loginView = new LoginView();
        primaryStage.setTitle("Airline");
        primaryStage.setScene(loginView.getScene(primaryStage));
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void seedDemoAccounts(UserManager userManager) {
        // The project currently keeps users in memory, so demo users must be recreated at startup.
        if (!userManager.getAllUsers().isEmpty()) {
            return;
        }

        userManager.registerUser(new Admin(
                "Demo Admin", "admin@mail.com", "admin123456789", "DEMO-ADMIN"));
        userManager.registerUser(new StandardPassenger(
                "Demo Passenger", "passenger@mail.com", "pass123456789", "DEMOPASS", "+20 100 000 0001"));
        userManager.registerUser(new FrequentFlyerPassenger(
                "Demo Flyer", "flyer@mail.com", "flyer123456789", "DEMOFLYER", "+20 100 000 0002", 0, "Bronze"));
    }

    private void seedDemoFlights() {
        AirlineSystem system = AirlineSystem.getInstance();
        if (!system.getFlightManager().getAllFlights().isEmpty()) {
            return;
        }

        Airport cairo = new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt");
        Airport hurghada = new Airport("HRG", "Hurghada International Airport", "Hurghada", "Egypt");
        Airport luxor = new Airport("LXR", "Luxor International Airport", "Luxor", "Egypt");
        Airport dubai = new Airport("DXB", "Dubai International Airport", "Dubai", "United Arab Emirates");
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        addDemoFlight(new DomesticFlight("NA101", 90, cairo, hurghada, 7,
                tomorrow.atTime(8, 30), tomorrow.atTime(10, 0)));
        addDemoFlight(new DomesticFlight("NA102", 85, hurghada, cairo, 7,
                tomorrow.plusDays(5).atTime(20, 15), tomorrow.plusDays(5).atTime(21, 45)));
        addDemoFlight(new DomesticFlight("NA310", 78, cairo, luxor, 7,
                tomorrow.plusDays(3).atTime(7, 45), tomorrow.plusDays(3).atTime(9, 0)));
        addDemoFlight(new InternationalFlight("GS402", 330, cairo, dubai, 35, "Check destination requirements",
                tomorrow.plusDays(4).atTime(14, 20), tomorrow.plusDays(4).atTime(18, 0)));
    }

    private void addDemoFlight(Flight flight) {
        AirlineSystem system = AirlineSystem.getInstance();
        system.getFlightManager().addFlight(flight);
        for (int row = 1; row <= 12; row++) {
            system.getSeatManager().addSeat(flight, new Seat(row + "A", SeatClass.ECONOMY));
            system.getSeatManager().addSeat(flight, new Seat(row + "B", SeatClass.ECONOMY));
        }
        system.getSeatManager().addSeat(flight, new Seat("1C", SeatClass.BUSINESS));
        system.getSeatManager().addSeat(flight, new Seat("1D", SeatClass.FIRST_CLASS));
    }

}

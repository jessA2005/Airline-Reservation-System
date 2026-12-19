package com.airline.ui.controller;

import com.airline.booking.Booking;
import com.airline.booking.BookingManager;
import com.airline.booking.Seat;
import com.airline.booking.SeatClass;
import com.airline.booking.SeatManager;
import com.airline.flight.*;
import com.airline.payment.CreditCardPayment;
import com.airline.payment.DigitalWalletPayment;
import com.airline.payment.Payment;
import com.airline.payment.PaymentManager;
import com.airline.payment.PaymentMethod;
import com.airline.ui.util.Admin.AdminAirlines;
import com.airline.ui.util.Admin.AdminAirports;
import com.airline.ui.util.Admin.AdminBookings;
import com.airline.ui.util.Admin.AdminFlights;
import com.airline.ui.util.Admin.AdminOverview;
import com.airline.ui.util.Admin.AdminPayments;
import com.airline.ui.util.Admin.AdminUsers;
import com.airline.ui.util.Login.LoginView;
import com.airline.user.Admin;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import com.airline.user.StandardPassenger;
import com.airline.user.UserManager;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdminController {
    // One shared set of data for all admin pages
    private static final FlightManager flightManager = new FlightManager();
    private static final AirlineManager airlineManager = new AirlineManager();
    private static final UserManager userManager = new UserManager();
    private static final BookingManager bookingManager = new BookingManager();
    private static final PaymentManager paymentManager = new PaymentManager();
    private static final List<Airport> airports = new ArrayList<>();

    private final Stage stage;
    private final Pane contentArea; 

    public AdminController(Stage stage, Pane contentArea) {
        this.stage = stage;
        this.contentArea = contentArea;
    }

    public static FlightManager getFlightManager() {
        return flightManager;
    }

    public static AirlineManager getAirlineManager() {
        return airlineManager;
    }

    public static UserManager getUserManager() {
        return userManager;
    }

    public static BookingManager getBookingManager() {
        return bookingManager;
    }

    public static PaymentManager getPaymentManager() {
        return paymentManager;
    }

    public static List<Airport> getAirports() {
        return airports;
    }

    public void goTo(String page) {
        switch (page) {
            case "Overview": contentArea.getChildren().setAll(new AdminOverview().getContentView()); break;
            case "Flights":  contentArea.getChildren().setAll(new AdminFlights().getContentView()); break;
            case "Airlines": contentArea.getChildren().setAll(new AdminAirlines().getContentView()); break;
            case "Airports": contentArea.getChildren().setAll(new AdminAirports().getContentView()); break;
            case "Users":    contentArea.getChildren().setAll(new AdminUsers().getContentView()); break;
            case "Bookings": contentArea.getChildren().setAll(new AdminBookings().getContentView()); break;
            case "Payments": contentArea.getChildren().setAll(new AdminPayments().getContentView()); break;
        }
    }

    public void logout() {
        stage.setScene(new LoginView().getScene(stage));
    }

    private static void seedSampleData() {
        Airport cai = new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt");
        Airport hrg = new Airport("HRG", "Hurghada International Airport", "Hurghada", "Egypt");
        Airport dxb = new Airport("DXB", "Dubai International Airport", "Dubai", "UAE");
        Airport lhr = new Airport("LHR", "Heathrow Airport", "London", "United Kingdom");
        Airport jfk = new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA");
        Airport hnd = new Airport("HND", "Haneda Airport", "Tokyo", "Japan");
        Airport itm = new Airport("ITM", "Itami Airport", "Osaka", "Japan");
        Airport fra = new Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany");
        Airport sin = new Airport("SIN", "Changi Airport", "Singapore", "Singapore");
        Airport lax = new Airport("LAX", "Los Angeles International Airport", "Los Angeles", "USA");
        Airport cdg = new Airport("CDG", "Charles de Gaulle Airport", "Paris", "France");
        airports.addAll(List.of(cai, hrg, dxb, lhr, jfk, hnd, itm, fra, sin, lax, cdg));

        StandardPassenger sara = new StandardPassenger("Sara Ahmed", "sara@example.com", "pass123", "A12345678", "01000000001");
        FrequentFlyerPassenger omar = new FrequentFlyerPassenger("Omar Hassan", "omar@example.com", "pass123", "B98765432", "01000000002", 1384, "Gold");
        userManager.registerUser(new Admin("System Admin", "admin@airline.com", "admin123", "EMP-001"));
        userManager.registerUser(sara);
        userManager.registerUser(omar);

        airlineManager.addAirline(new Airline("NA", "Nile Air", "Egypt"));
        airlineManager.addAirline(new Airline("GS", "Gulf Skies", "United Arab Emirates"));
        airlineManager.addAirline(new Airline("AT", "Atlas Airways", "United Kingdom"));

        Flight f101 = new DomesticFlight("FL-101", 145.00, cai, hrg, 12.00,
                LocalDateTime.of(2026, 12, 15, 8, 30), LocalDateTime.of(2026, 12, 15, 9, 40));
        Flight f204 = new InternationalFlight("FL-204", 380.50, cai, dxb, 45.00, "Visa on arrival",
                LocalDateTime.of(2026, 12, 18, 13, 15), LocalDateTime.of(2026, 12, 18, 18, 45));
        Flight f310 = new InternationalFlight("FL-310", 620.00, lhr, jfk, 110.00, "ESTA required",
                LocalDateTime.of(2026, 12, 20, 22, 0), LocalDateTime.of(2026, 12, 21, 1, 15));
        flightManager.addFlight(f101);
        flightManager.addFlight(f204);
        flightManager.addFlight(f310);
        flightManager.addFlight(new DomesticFlight("FL-412", 95.75, hnd, itm, 10.00,
                LocalDateTime.of(2026, 12, 22, 7, 0), LocalDateTime.of(2026, 12, 22, 8, 10)));
        flightManager.addFlight(new InternationalFlight("FL-508", 890.00, fra, sin, 120.00, "Visa required",
                LocalDateTime.of(2026, 12, 26, 14, 20), LocalDateTime.of(2026, 12, 27, 9, 30)));
        flightManager.addFlight(new InternationalFlight("FL-619", 745.25, lax, cdg, 95.00, "No visa for 90 days",
                LocalDateTime.of(2026, 12, 29, 16, 40), LocalDateTime.of(2026, 12, 30, 12, 25)));

        SeatManager seats = bookingManager.getSeatManager();
        seats.addSeat(f101, new Seat("12A", SeatClass.ECONOMY));
        seats.addSeat(f204, new Seat("3A", SeatClass.BUSINESS));
        seats.addSeat(f310, new Seat("1C", SeatClass.FIRST_CLASS));
        try {
            addPaidBooking(sara, f101, "12A", "PAY-5001", new CreditCardPayment("4111111111111111", "Sara Ahmed"));
            addPaidBooking(omar, f204, "3A", "PAY-5002", new DigitalWalletPayment("PayPal", "omar@example.com"));
            addPaidBooking(omar, f310, "1C", "PAY-5003", new CreditCardPayment("5500000000000004", "Omar Hassan"));
        } catch (Exception e) {
            throw new IllegalStateException("Sample data failed: " + e.getMessage(), e);
        }
    }

    private static void addPaidBooking(Passenger passenger, Flight flight, String seatNumber,
                                    String paymentId, PaymentMethod method) throws Exception {
        Booking booking = bookingManager.createBooking(passenger, flight, seatNumber);
        booking.confirmBooking();
        Payment payment = new Payment(paymentId, booking.getTotalAmount());
        paymentManager.processPayment(payment, method);
        booking.attachPayment(paymentId);
    }
}

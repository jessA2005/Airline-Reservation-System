# Airline Management System

## Project overview

A Java desktop application for managing airline data and passenger bookings. It has login and account creation screens, a passenger flow for searching flights and managing bookings, and an admin dashboard for managing users, airlines, airports, flights, bookings, and payments. The application is an in-memory, single-process program: its data is reset when it is restarted.

The application is a modular monolith organized into four logical layers, with MVC inside the Presentation layer. All layers run in one Java process and share one `AirlineSystem` instance; this is not a microservices deployment.

## Requirements and running

- JDK 17 or newer. Maven compiles the application with Java release 17.
- Maven 3.6 or newer, or an IDE with Maven support such as NetBeans.
- A desktop environment that can open JavaFX windows.

From the directory containing `pom.xml`, start the application with:

```shell
mvn javafx:run
```

Run the automated tests with:

```shell
mvn test
```

The JavaFX Maven plugin is configured to launch `com.airline.Main`. For IDE run configurations, use that class or the Maven goal `javafx:run`. Running a JavaFX `Application` directly with a plain Java command can fail if JavaFX runtime modules are not on the launch path.

At startup, `Main` seeds demo users and flights only when the corresponding managers are empty. Demo login credentials are:

| Role               | Email                | Password         |
| ------------------ | -------------------- | ---------------- |
| Admin              | `admin@mail.com`     | `admin123456789` |
| Standard passenger | `passenger@mail.com` | `pass123456789`  |
| Frequent flyer     | `flyer@mail.com`     | `flyer123456789` |

Demo flights use Cairo (`CAI`), Hurghada (`HRG`), Luxor (`LXR`), and Dubai (`DXB`) airports and are seeded for future dates. They are sample data, not real schedules.

## Main user workflows

### Account creation and login

`SignupView` gathers account information and delegates account creation to `SignupController`, which constructs a `StandardPassenger` or `FrequentFlyerPassenger` and calls `UserManager.registerUser`. Password confirmation and the minimum six-character check are performed in the view/controller flow for immediate feedback; account and passenger field validation is enforced in backend model/manager code as well. `User` stores a BCrypt password hash and `UserManager.authenticate` checks the submitted password against that hash. `LoginController` routes an authenticated passenger to the passenger area and an admin to the admin dashboard.

### Search and reserve a seat

The passenger selects origin, destination, and travel date. `SearchFlightsController` reads flights and airports from the shared system, filters matching flights, excludes past departures, and displays availability. `SelectSeatController` shows available seats in a cabin and the estimated price, including the frequent-flyer discount. Selecting a seat calls `AirlineSystem.bookSeat`, which delegates to `BookingManager` to validate the flight and seat, calculate the price, reserve the seat, and create a pending booking. A pending booking has not been paid for and does not yet have a ticket.

### Pay, confirm, and receive a ticket

The passenger opens My Bookings and chooses payment. `AirlineSystem.payAndConfirm` coordinates the cross-module operation: it checks the pending booking, processes payment, records the payment ID, confirms the booking, creates a ticket, and notifies booking listeners. A declined payment leaves the booking pending so payment can be retried. The payment implementations in this project simulate payment; they do not connect to a real payment provider.

### Cancel and refund

Cancellation starts from My Bookings and passes through `AirlineSystem.cancelBooking`. The booking is cancelled and its seat released; a valid ticket is cancelled too. If the booking had a payment, the payment manager applies the configured refund policy and asks the payment method to refund. A refund is only possible when that payment implementation supports refunds. Loyalty listeners can respond to booking confirmation and cancellation events.

## Architecture and package guide

`Main` is the JavaFX application entry point. It creates `AppContext`, seeds sample data, creates a `SceneNavigator`, and shows the login view. `AppContext` gets the shared `AirlineSystem` and registers the loyalty listener. `AirlineSystem` is the composition point for managers and coordinates workflows that span bookings, payments, tickets, and events. Managers own module-level operations; the system class is not a replacement for those managers.

| Package                          | Responsibility                                                        |
| -------------------------------- | --------------------------------------------------------------------- |
| `com.airline`                    | JavaFX entry point and demo data setup.                               |
| `com.airline.user`               | Users, admins, passenger types, password handling, and user manager.  |
| `com.airline.user.repository`    | User repository interface and in-memory implementation.               |
| `com.airline.flight`             | Airlines, airports, domestic/international flights, and managers.     |
| `com.airline.flight.repository`  | Airline and flight repository abstractions and in-memory stores.      |
| `com.airline.flight.filter`      | Reusable flight search predicates, including route matching.          |
| `com.airline.booking`            | Seats, seat management, booking state, and booking manager.           |
| `com.airline.booking.repository` | Booking repository abstraction and in-memory implementation.          |
| `com.airline.booking.pricing`    | Booking price calculation strategy.                                   |
| `com.airline.booking.exception`  | Booking and seat domain exceptions.                                   |
| `com.airline.payment`            | Payments, payment methods, statuses, and payment manager.             |
| `com.airline.payment.repository` | Payment repository abstraction and in-memory implementation.          |
| `com.airline.payment.policy`     | Refund policy abstraction and its current full-refund policy.         |
| `com.airline.ticket`             | Ticket state and ticket manager.                                      |
| `com.airline.ticket.repository`  | Ticket repository abstraction and in-memory implementation.           |
| `com.airline.system`             | Shared application context and cross-manager workflows.               |
| `com.airline.system.event`       | Booking event contract and loyalty points listener.                   |
| `com.airline.ui`                 | Login and signup views.                                               |
| `com.airline.ui.passenger`       | Passenger search, seat selection, bookings, profile, and shell views. |
| `com.airline.ui.controller`      | Event handlers and view-facing adapters that call backend services.   |
| `com.airline.ui.navigation`      | Scene switching between login, signup, passenger, and admin screens.  |
| `com.airline.ui.util.Admin`      | Admin dashboard and its management pages.                             |
| `src/main/resources`             | Shared JavaFX stylesheet and application logo.                        |
| `src/test/java`                  | JUnit 5 unit tests.                                                   |

The repository interfaces make storage replaceable, but the current implementations are in-memory. The project has no database, persistence across restarts, network API, or external payment gateway.

### Four-layer architecture and MVC

The four layers describe responsibilities rather than one-to-one package names. The Model in MVC is not a single `Model` class: it is represented by the application services and domain objects used by the controllers.

| Layer | What belongs here | Project examples |
| --- | --- | --- |
| Presentation (MVC) | JavaFX screens, event handlers, and navigation | `LoginView`, `SearchFlightsView`, `AdminView`; `LoginController`, `SearchFlightsController`, `AdminController`; `SceneNavigator` |
| Application / service | Coordinates use cases and manages module operations | `AirlineSystem`, `UserManager`, `FlightManager`, `BookingManager`, `PaymentManager`, `TicketManager`, `SeatManager`, `AirlineManager` |
| Domain | Business objects, state, rules, and extension contracts | `User`, `Flight`, `Booking`, `Payment`, `Ticket`, their subtypes and enums, pricing strategies, filters, refund policies, and domain exceptions |
| Persistence | Storage contracts and storage adapters | repository interfaces and `InMemory*Repository` implementations |

Controllers call application services; services coordinate domain objects and use repository contracts. The in-memory repositories implement those contracts. This is a logical layered design in the current codebase, not a claim that every class has a dedicated package or that data survives an application restart.

## Important domain rules

- New accounts are validated by backend classes/managers; passwords are hashed with BCrypt and are not stored as plain text.
- Only future flights can be added/booked; passenger search also hides flights whose departure time has passed.
- Seats belong to a flight and can only be reserved once at a time.
- Creating a booking reserves a seat and creates a pending booking. Payment confirmation is a separate step.
- Tickets are issued only after successful payment and confirmation.
- A cancellation releases the seat and cancels an issued ticket; a refund depends on the payment and refund policy.
- The current data stores are process-local. Restarting the app loses accounts, bookings, payments, tickets, and any changes made in the admin screens.

## Tests

Tests use JUnit 5 and focus on individual classes and their direct collaborators. They assert successful outcomes, rejected operations, and state changes for user validation/password behavior, flight and airline management, flight filtering, booking and seat rules, payment/refund behavior, ticket behavior, booking pricing/repository behavior, and passenger flight search. Execute them with `mvn test`; Maven writes reports under `target/surefire-reports`.

## UML diagrams

The overview diagrams use color to separate domain models, services/controllers, interfaces, and UI views. The detailed diagrams below retain the fuller class relationships and key operations. Constructors and routine accessors are omitted to keep the UML readable.

**Color key:** blue = domain model, green = manager/service/controller, gold = interface or contract, purple = in-memory repository, pink = enum/state, red = exception, and rose = JavaFX view.

### Four-layer architecture with MVC presentation

```mermaid
classDiagram
    namespace Presentation_MVC {
        class Main
        class SceneNavigator
        class SearchFlightsView
        class SearchFlightsController
        class AdminView
        class AdminController
    }
    namespace Application_Services {
        class AirlineSystem
        class FlightManager
        class BookingManager
        class PaymentManager
        class TicketManager
    }
    namespace Domain_Model {
        class Flight
        class DomesticFlight
        class InternationalFlight
        class Booking
        class Payment
        class Ticket
        class FlightFilter
        class PricingStrategy
    }
    namespace Persistence_Adapters {
        class FlightRepository
        class InMemoryFlightRepository
        class BookingRepository
        class InMemoryBookingRepository
    }

    Main ..> SceneNavigator : launches
    SceneNavigator ..> SearchFlightsView : displays
    SearchFlightsView ..> SearchFlightsController : sends user actions
    SearchFlightsController ..> AirlineSystem : requests use cases
    AdminView ..> AdminController : sends user actions
    AdminController ..> AirlineSystem : requests use cases
    AirlineSystem --> FlightManager : coordinates
    AirlineSystem --> BookingManager : coordinates
    AirlineSystem --> PaymentManager : coordinates
    AirlineSystem --> TicketManager : coordinates
    FlightManager --> Flight : manages and sorts
    BookingManager --> Booking : creates and updates
    PaymentManager --> Payment : processes
    TicketManager --> Ticket : issues
    Flight <|-- DomesticFlight
    Flight <|-- InternationalFlight
    FlightManager --> FlightRepository : depends on contract
    FlightRepository <|.. InMemoryFlightRepository : implements
    BookingManager --> BookingRepository : depends on contract
    BookingRepository <|.. InMemoryBookingRepository : implements

    classDef presentation fill:#ffe4e6,stroke:#e11d48,stroke-width:2px,color:#172033
    classDef application fill:#dcfce7,stroke:#16a34a,stroke-width:2px,color:#172033
    classDef domain fill:#dbeafe,stroke:#2563eb,stroke-width:2px,color:#172033
    classDef persistence fill:#ede9fe,stroke:#7c3aed,stroke-width:2px,color:#172033
    class Main presentation
    class SceneNavigator presentation
    class SearchFlightsView presentation
    class SearchFlightsController presentation
    class AdminView presentation
    class AdminController presentation
    class AirlineSystem application
    class FlightManager application
    class BookingManager application
    class PaymentManager application
    class TicketManager application
    class Flight domain
    class DomesticFlight domain
    class InternationalFlight domain
    class Booking domain
    class Payment domain
    class Ticket domain
    class FlightFilter domain
    class PricingStrategy domain
    class FlightRepository persistence
    class InMemoryFlightRepository persistence
    class BookingRepository persistence
    class InMemoryBookingRepository persistence
```

### Backend and domain UML

#### At a glance

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryTextColor":"#172033","lineColor":"#64748b"}}}%%
classDiagram
    class User {
        <<abstract>>
    }
    class Admin
    class Passenger {
        <<abstract>>
    }
    class StandardPassenger
    class FrequentFlyerPassenger
    class Flight {
        <<abstract>>
        +calculatePrice() double
        +compareTo(Flight) int
    }
    class DomesticFlight
    class InternationalFlight
    class Comparable {
        <<interface>>
    }
    class FlightManager {
        +sortFlights(List~T~) void
    }
    class BookingManager
    class Booking
    class PaymentManager
    class Payment
    class TicketManager
    class Ticket
    class CreditCardPayment
    class DigitalWalletPayment
    class PaymentMethod {
        <<interface>>
    }
    class Refundable {
        <<interface>>
    }

    User <|-- Admin
    User <|-- Passenger
    Passenger <|-- StandardPassenger
    Passenger <|-- FrequentFlyerPassenger
    Flight <|-- DomesticFlight
    Flight <|-- InternationalFlight
    Flight ..|> Comparable : implements
    FlightManager --> Flight : manages and sorts
    BookingManager --> Booking : creates and manages
    PaymentManager --> Payment : processes
    TicketManager --> Ticket : issues and cancels
    PaymentMethod <|.. CreditCardPayment
    PaymentMethod <|.. DigitalWalletPayment
    Refundable <|.. CreditCardPayment
    Refundable <|.. DigitalWalletPayment

    classDef model fill:#dbeafe,stroke:#2563eb,stroke-width:2px,color:#172033
    classDef service fill:#dcfce7,stroke:#16a34a,stroke-width:2px,color:#172033
    classDef contract fill:#fef3c7,stroke:#d97706,stroke-width:2px,color:#172033
    class User model
    class Admin model
    class Passenger model
    class StandardPassenger model
    class FrequentFlyerPassenger model
    class Flight model
    class DomesticFlight model
    class InternationalFlight model
    class Booking model
    class Payment model
    class Ticket model
    class CreditCardPayment model
    class DigitalWalletPayment model
    class FlightManager service
    class BookingManager service
    class PaymentManager service
    class TicketManager service
    class Comparable contract
    class PaymentMethod contract
    class Refundable contract
```

`FlightManager.sortFlights` is generic: `<T extends Comparable<T>>`. `Flight` implements `Comparable<Flight>` by comparing calculated prices, and the passenger search screen now calls this method from its **Price: Low to High** action.

#### Detailed backend relationships

```mermaid
classDiagram
    class User {
        <<abstract>>
        #int userId
        #String name
        #String email
        -String passwordHash
        #boolean isLoggedIn
        +login() void
        +logout() void
        +getProfile() String
        +getName() String
        +getEmail() String
    }

    class Admin {
        -String employeeId
        +getEmployeeId() String
    }

    class Passenger {
        <<abstract>>
        #String passportNumber
        #String phoneNumber
        +getBookings(BookingManager) List~Booking~
        +cancelBooking(String, BookingManager) Booking
        +displayInfo() String
    }

    class StandardPassenger {
        +displayInfo() String
    }

    class FrequentFlyerPassenger {
        -int loyaltyPoints
        -String membershipLevel
        +addPoints(int) String
        +redeemPoints(int) String
        +getLoyaltyPoints() int
        +getMembershipLevel() String
    }

    class UserManager {
        -UserRepository repository
        +registerUser(User) String
        +authenticate(String, String) User
        +findUser(int) User
        +removeUser(int) boolean
        +getAllUsers() List~User~
    }

    class UserRepository {
        <<interface>>
        +save(User) void
        +findById(int) User
        +findByEmail(String) User
        +deleteById(int) boolean
        +findAll() List~User~
    }

    class InMemoryUserRepository

    User <|-- Admin
    User <|-- Passenger
    Passenger <|-- StandardPassenger
    Passenger <|-- FrequentFlyerPassenger
    UserManager --> UserRepository : uses
    UserRepository <|.. InMemoryUserRepository
    UserManager o-- User : manages

    class Airline {
        -String airlineId
        -String name
        -String country
        +getAirlineId() String
        +getName() String
        +getCountry() String
    }

    class Airport {
        -String airportCode
        -String name
        -String city
        -String country
        +getAirportCode() String
        +getName() String
        +getCity() String
        +getCountry() String
    }

    class Flight {
        <<abstract>>
        #String flightId
        #double basePrice
        #Airport origin
        #Airport destination
        -LocalDateTime departureTime
        -LocalDateTime arrivalTime
        +calculatePrice() double
        +getDepartureTime() LocalDateTime
        +getArrivalTime() LocalDateTime
        +compareTo(Flight) int
    }

    class Comparable {
        <<interface>>
        +compareTo(Flight) int
    }

    class DomesticFlight {
        -double domesticTax
        +calculatePrice() double
    }

    class InternationalFlight {
        -double internationalTax
        -String visaRequirements
        +calculatePrice() double
        +getInternationalTax() double
        +getVisaRequirements() String
    }

    class AirlineManager {
        -AirlineRepository repository
        +addAirline(Airline) void
        +removeAirline(String) boolean
        +findAirline(String) Airline
        +getAllAirlines() List~Airline~
    }

    class FlightManager {
        -FlightRepository repository
        +addFlight(Flight) void
        +removeFlight(String) boolean
        +findFlight(String) Flight
        +searchFlights(FlightFilter) List~Flight~
        +searchFlights(String, String) List~Flight~
        +getAllFlights() List~Flight~
        +sortFlights(List~T~) void
    }

    class AirlineRepository {
        <<interface>>
        +save(Airline) void
        +findById(String) Airline
        +findAll() List~Airline~
        +deleteById(String) boolean
    }

    class InMemoryAirlineRepository

    class FlightRepository {
        <<interface>>
        +save(Flight) void
        +findById(String) Flight
        +findAll() List~Flight~
        +deleteById(String) boolean
    }

    class InMemoryFlightRepository

    class FlightFilter {
        <<interface>>
        +matches(Flight) boolean
    }

    class RouteFlightFilter {
        -String from
        -String to
        +matches(Flight) boolean
    }

    Flight <|-- DomesticFlight
    Flight <|-- InternationalFlight
    Flight ..|> Comparable : implements Comparable~Flight~
    Flight --> Airport : origin
    Flight --> Airport : destination
    AirlineManager --> AirlineRepository : uses
    AirlineRepository <|.. InMemoryAirlineRepository
    AirlineManager o-- Airline : manages
    FlightManager --> FlightRepository : uses
    FlightRepository <|.. InMemoryFlightRepository
    FlightManager o-- Flight : manages
    FlightManager ..> FlightFilter : filters with
    FlightFilter <|.. RouteFlightFilter

    class Seat {
        -String seatNumber
        -SeatClass seatClass
        -boolean available
        +reserve() boolean
        +release() void
        +getSeatNumber() String
        +getSeatClass() SeatClass
    }

    class SeatManager {
        -Map seats
        +addSeat(Flight, Seat) void
        +getSeats(Flight) List~Seat~
        +getAvailableSeats(Flight) List~Seat~
        +findSeat(Flight, String) Seat
        +belongsTo(Flight, Seat) boolean
    }

    class Booking {
        -String bookingId
        -BookingStatus status
        -double totalAmount
        -Passenger passenger
        -Flight flight
        -Seat seat
        -String paymentId
        +confirmBooking() void
        +cancelBooking() void
        +calculateTotal() double
        +getTotalAmount() double
        +attachPayment(String) void
    }

    class BookingManager {
        -BookingRepository repository
        -SeatManager seatManager
        -PricingStrategy pricingStrategy
        +createBooking(Passenger, Flight, Seat) Booking
        +findBooking(String) Booking
        +confirmBooking(String) Booking
        +cancelBooking(String) Booking
        +getBookingsForPassenger(Passenger) List~Booking~
        +getBookingsForFlight(Flight) List~Booking~
        +getAllBookings() List~Booking~
    }

    class BookingRepository {
        <<interface>>
        +save(Booking) void
        +findById(String) Booking
        +findByPassenger(Passenger) List~Booking~
        +findByFlight(Flight) List~Booking~
        +findAll() List~Booking~
    }

    class InMemoryBookingRepository

    class PricingStrategy {
        <<interface>>
        +calculate(Flight, Seat, Passenger) double
    }

    class StandardPricingStrategy {
        +calculate(Flight, Seat, Passenger) double
    }

    class SeatClass {
        <<enumeration>>
        ECONOMY
        BUSINESS
        FIRST_CLASS
    }

    class BookingStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        CANCELLED
    }

    class InvalidBookingException {
        <<exception>>
    }

    class SeatUnavailableException {
        <<exception>>
    }

    Seat --> SeatClass
    SeatManager o-- Seat : tracks
    Booking --> Passenger : passenger
    Booking --> Flight : flight
    Booking --> Seat : seat
    Booking --> BookingStatus
    BookingManager --> BookingRepository : uses
    BookingRepository <|.. InMemoryBookingRepository
    BookingManager --> SeatManager : reserves seats
    BookingManager --> PricingStrategy : prices bookings
    BookingManager ..> InvalidBookingException : throws
    BookingManager ..> SeatUnavailableException : throws
    PricingStrategy <|.. StandardPricingStrategy
    BookingManager o-- Booking : manages

    class Payment {
        -String paymentId
        -double amount
        -PaymentStatus status
        -PaymentMethod paymentMethod
        +processPayment(PaymentMethod) boolean
        +cancelPayment() void
        +getPaymentStatus() PaymentStatus
        +getAmount() double
    }

    class PaymentManager {
        -PaymentRepository paymentRepository
        -RefundPolicy refundPolicy
        +processPayment(Payment, PaymentMethod) boolean
        +findPayment(String) Payment
        +processRefund(String) boolean
        +getAllPayments() List~Payment~
    }

    class PaymentRepository {
        <<interface>>
        +save(Payment) void
        +findById(String) Payment
        +findAll() List~Payment~
    }

    class InMemoryPaymentRepository

    class PaymentMethod {
        <<interface>>
        +pay(double) boolean
    }

    class Refundable {
        <<interface>>
        +refund(double) boolean
    }

    class CreditCardPayment {
        -String cardNumber
        -String cardHolderName
        +pay(double) boolean
        +refund(double) boolean
        +getMaskedCardNumber() String
    }

    class DigitalWalletPayment {
        -String walletProvider
        -String walletAccount
        +pay(double) boolean
        +refund(double) boolean
        +getMaskedWalletAccount() String
    }

    class RefundPolicy {
        <<interface>>
        +calculateRefundAmount(Payment) double
    }

    class FullRefundPolicy {
        +calculateRefundAmount(Payment) double
    }

    class PaymentStatus {
        <<enumeration>>
        PENDING
        SUCCESSFUL
        FAILED
        REFUNDED
    }

    PaymentManager --> PaymentRepository : uses
    PaymentRepository <|.. InMemoryPaymentRepository
    PaymentManager --> RefundPolicy : uses
    RefundPolicy <|.. FullRefundPolicy
    PaymentManager o-- Payment : manages
    PaymentMethod <|.. CreditCardPayment
    PaymentMethod <|.. DigitalWalletPayment
    Refundable <|.. CreditCardPayment
    Refundable <|.. DigitalWalletPayment
    Payment --> PaymentMethod : method
    Payment --> PaymentStatus

    class Ticket {
        -String ticketId
        -TicketStatus status
        -Booking booking
        +cancelTicket() void
        +getTicketId() String
        +getStatus() TicketStatus
    }

    class TicketManager {
        -TicketRepository repository
        +generateTicket(Booking) Ticket
        +findTicket(String) Ticket
        +findTicketByBooking(Booking) Ticket
        +cancelTicket(String) void
        +getAllTickets() List~Ticket~
    }

    class TicketRepository {
        <<interface>>
        +save(Ticket) void
        +findById(String) Ticket
        +findLatestByBooking(Booking) Ticket
        +findAll() List~Ticket~
    }

    class InMemoryTicketRepository

    class TicketStatus {
        <<enumeration>>
        VALID
        CANCELLED
    }

    Ticket --> Booking : booking
    Ticket --> TicketStatus
    TicketManager --> TicketRepository : uses
    TicketRepository <|.. InMemoryTicketRepository
    TicketManager o-- Ticket : manages

    class AirlineSystem {
        -UserManager userManager
        -FlightManager flightManager
        -AirlineManager airlineManager
        -SeatManager seatManager
        -BookingManager bookingManager
        -TicketManager ticketManager
        -PaymentManager paymentManager
        -List~BookingEventListener~ listeners
        +getInstance() AirlineSystem
        +bookSeat(Passenger, Flight, String) Booking
        +payAndConfirm(String, PaymentMethod) Ticket
        +cancelBooking(Passenger, String) boolean
        +getTicket(Booking) Ticket
        +addBookingEventListener(BookingEventListener) void
    }

    class AppContext {
        -AirlineSystem system
        +getSystem() AirlineSystem
    }

    class BookingEventListener {
        <<interface>>
        +onBookingConfirmed(Booking, Ticket) void
        +onBookingCancelled(Booking, boolean) void
    }

    class LoyaltyPointsListener {
        -int earnedPoints
        +onBookingConfirmed(Booking, Ticket) void
        +onBookingCancelled(Booking, boolean) void
    }

    AirlineSystem *-- UserManager
    AirlineSystem *-- FlightManager
    AirlineSystem *-- AirlineManager
    AirlineSystem *-- SeatManager
    AirlineSystem *-- BookingManager
    AirlineSystem *-- TicketManager
    AirlineSystem *-- PaymentManager
    AirlineSystem o-- BookingEventListener : notifies
    BookingEventListener <|.. LoyaltyPointsListener
    AirlineSystem ..> Booking : coordinates
    AirlineSystem ..> Payment : coordinates
    AirlineSystem ..> Ticket : coordinates
    AppContext --> AirlineSystem : configures

    classDef model fill:#dbeafe,stroke:#2563eb,stroke-width:2px,color:#172033
    classDef service fill:#dcfce7,stroke:#16a34a,stroke-width:2px,color:#172033
    classDef contract fill:#fef3c7,stroke:#d97706,stroke-width:2px,color:#172033
    classDef storage fill:#ede9fe,stroke:#7c3aed,stroke-width:2px,color:#172033
    classDef state fill:#fce7f3,stroke:#db2777,stroke-width:2px,color:#172033
    classDef error fill:#fee2e2,stroke:#dc2626,stroke-width:2px,color:#172033
    class User model
    class Admin model
    class Passenger model
    class StandardPassenger model
    class FrequentFlyerPassenger model
    class Airline model
    class Airport model
    class Flight model
    class DomesticFlight model
    class InternationalFlight model
    class Seat model
    class Booking model
    class Payment model
    class Ticket model
    class UserManager service
    class AirlineManager service
    class FlightManager service
    class SeatManager service
    class BookingManager service
    class PaymentManager service
    class TicketManager service
    class AirlineSystem service
    class AppContext service
    class LoyaltyPointsListener service
    class UserRepository contract
    class AirlineRepository contract
    class FlightRepository contract
    class FlightFilter contract
    class Comparable contract
    class BookingRepository contract
    class PricingStrategy contract
    class PaymentRepository contract
    class PaymentMethod contract
    class Refundable contract
    class RefundPolicy contract
    class TicketRepository contract
    class BookingEventListener contract
    class InMemoryUserRepository storage
    class InMemoryAirlineRepository storage
    class InMemoryFlightRepository storage
    class InMemoryBookingRepository storage
    class InMemoryPaymentRepository storage
    class InMemoryTicketRepository storage
    class SeatClass state
    class BookingStatus state
    class PaymentStatus state
    class TicketStatus state
    class InvalidBookingException error
    class SeatUnavailableException error
```

## JavaFX UI and controller UML

This diagram shows the UI entry point, navigation, and the controller methods that connect UI actions to backend services. The passenger search controller includes the generic price-sort path used by the view.

```mermaid
classDiagram
    class Main {
        +start(Stage) void
        +main(String[]) void
        -seedDemoAccounts(UserManager) void
        -seedDemoFlights(AirlineSystem) void
        -addDemoFlight(AirlineSystem, Flight) void
    }

    class AppContext {
        -AirlineSystem system
        +AppContext()
        +getSystem() AirlineSystem
    }

    class SceneNavigator {
        -Stage stage
        -AirlineSystem system
        +showLogin() void
        +showSignup() void
        +showPassenger(Passenger) void
        +showAdmin() void
    }

    class LoginController {
        +onLoginBtnClicked() void
        +fillDemoAccount(String, String) void
    }

    class SignupController {
        +onCreateAccountClicked() void
    }

    class PassengerController {
        +showSearchFlights() void
        +showSelectSeat(Flight) void
        +showMyBookings() void
        +showProfile() void
        +onSignOutClicked() void
    }

    class SearchFlightsController {
        +getAvailableAirports() List~Airport~
        +getAllFlights() List~Flight~
        +filterFlights(Airport, Airport, LocalDate) List~Flight~
        +sortFlightsByPrice(List~Flight~) List~Flight~
        +getAvailableSeatCount(Flight) int
        +onSelectSeatClicked(Flight) void
    }

    class SelectSeatController {
        +getDiscountRate() double
        +calculateCabinPrice(SeatClass) double
        +getAvailableSeatsForCabin(SeatClass) List~Seat~
        +onBackClicked() void
        +onConfirmBookingClicked(Seat) void
    }

    class MyBookingsController {
        +getPassengerBookings() List~Booking~
        +countActiveBookings(List~Booking~) long
        +countCancelledBookings(List~Booking~) long
        +calculateTotalSpent(List~Booking~) double
        +onBookFlightClicked() void
        +payBooking(Booking) boolean
        +showTicket(Booking) void
        +cancelBooking(Booking) boolean
    }

    class AdminController {
        +getFlightManager() FlightManager
        +getAirlineManager() AirlineManager
        +getUserManager() UserManager
        +getBookingManager() BookingManager
        +getPaymentManager() PaymentManager
        +getAirports() List~Airport~
        +goTo(String) void
        +logout() void
    }

    class LoginView
    class SignupView
    class PassengerView
    class AdminView
    class AdminOverview
    class AdminFlights
    class AdminAirlines
    class AdminAirports
    class AdminUsers
    class AdminBookings
    class AdminPayments
    class SearchFlightsView
    class SelectSeatView
    class MyBookingsView
    class ProfileView

    Main ..> AppContext : creates
    Main ..> SceneNavigator : starts UI
    Main ..> AirlineSystem : seeds demo data
    Main --|> Application : JavaFX entry point
    AppContext --> AirlineSystem : configures listeners
    SceneNavigator --> AirlineSystem : uses
    SceneNavigator ..> LoginView : displays
    SceneNavigator ..> SignupView : displays
    SceneNavigator ..> PassengerView : displays
    SceneNavigator ..> AdminView : displays
    LoginView ..> LoginController : delegates actions
    SignupView ..> SignupController : delegates actions
    PassengerView ..> PassengerController : delegates navigation
    SearchFlightsView ..> SearchFlightsController : delegates search
    SelectSeatView ..> SelectSeatController : delegates booking
    MyBookingsView ..> MyBookingsController : delegates booking actions
    ProfileView ..> PassengerController : uses passenger context
    AdminView ..> AdminController : delegates admin actions
    AdminController ..> AdminOverview : displays page
    AdminController ..> AdminFlights : displays page
    AdminController ..> AdminAirlines : displays page
    AdminController ..> AdminAirports : displays page
    AdminController ..> AdminUsers : displays page
    AdminController ..> AdminBookings : displays page
    AdminController ..> AdminPayments : displays page
    LoginController ..> UserManager : authenticates
    SignupController ..> UserManager : registers
    PassengerController ..> SceneNavigator : navigates
    PassengerController ..> AirlineSystem : accesses workflows
    SearchFlightsController ..> AirlineSystem : searches flights and seats
    SearchFlightsController ..> FlightManager : generic fare sort
    SelectSeatController ..> AirlineSystem : books and prices
    MyBookingsController ..> AirlineSystem : manages bookings, payment, tickets
    AdminController ..> AirlineSystem : accesses managers

    classDef app fill:#e0e7ff,stroke:#4f46e5,stroke-width:2px,color:#172033
    classDef controller fill:#dcfce7,stroke:#16a34a,stroke-width:2px,color:#172033
    classDef view fill:#ffe4e6,stroke:#e11d48,stroke-width:2px,color:#172033
    classDef backend fill:#dbeafe,stroke:#2563eb,stroke-width:2px,color:#172033
    class Main app
    class AppContext app
    class SceneNavigator app
    class LoginController controller
    class SignupController controller
    class PassengerController controller
    class SearchFlightsController controller
    class SelectSeatController controller
    class MyBookingsController controller
    class AdminController controller
    class LoginView view
    class SignupView view
    class PassengerView view
    class AdminView view
    class SearchFlightsView view
    class SelectSeatView view
    class MyBookingsView view
    class ProfileView view
    class AdminOverview view
    class AdminFlights view
    class AdminAirlines view
    class AdminAirports view
    class AdminUsers view
    class AdminBookings view
    class AdminPayments view
    class AirlineSystem backend
    class UserManager backend
    class FlightManager backend
    class BookingManager backend
    class PaymentManager backend
    class TicketManager backend
    class SeatManager backend
```

### How the UML maps to the marking scheme

- **Correct UML:** inheritance, interface realization, manager dependencies, repository implementations, and entity associations are shown across the diagrams.
- **OOP concepts:** `User` and `Flight` are abstract bases; passenger and flight subtypes override behavior; `FlightFilter`, `PricingStrategy`, `PaymentMethod`, `Refundable`, and booking listeners are contracts that allow implementations to vary.
- **Encapsulation and extension:** managers depend on repository interfaces and pricing/refund policies, while the in-memory repositories and concrete strategies can be replaced or extended with limited caller changes.
- **Generic sort demonstration:** the price-sort button in passenger flight search calls `SearchFlightsController.sortFlightsByPrice`, which delegates to `FlightManager.sortFlights`. `Flight.compareTo` compares calculated fares. The test `sortsComparableFlightsByCalculatedPrice` verifies the order.
- **Exception handling:** `BookingManager` reports invalid and unavailable bookings with domain exceptions; `SelectSeatController` catches booking failures and shows the message in the UI.
- **Connected JavaFX UI:** views delegate user actions to controllers, which call the shared `AirlineSystem` and managers.
- **Unit-testing bonus:** JUnit tests live under `src/test/java` and check normal results, rejected inputs, state transitions, and sorting. Keep the presentation examples focused on these isolated unit tests, consistent with the testing slides.

The presentation guidelines specify this 15-minute order:

| Segment                  |  Time | Project example                                                                                          |
| ------------------------ | ----: | -------------------------------------------------------------------------------------------------------- |
| System overview and UML  | 3 min | Start with the at-a-glance diagram, then explain the managers and shared system.                         |
| OOP concepts             | 3 min | Show `Flight` polymorphism and the `User` inheritance hierarchy; explain encapsulation and an interface. |
| Generic sort             | 1 min | Use the passenger search **Price: Low to High** action and point to `FlightManager.sortFlights`.         |
| Exception handling       | 1 min | Show `BookingManager` throwing domain exceptions and `SelectSeatController` handling them for display.   |
| GUI walkthrough          | 2 min | Trace a search action from `SearchFlightsView` to its controller and backend.                            |
| Live demo                | 3 min | Prepare login, search, sort, reserve, and a booking/payment path; have demo data ready.                  |
| Q&A and individual roles | 2 min | Each member should explain their own contribution and answer a question.                                 |

The code can demonstrate the technical criteria, but member names and individual contributions must be supplied by the team for the presentation.

These UMLs show the main design and relevant methods, not every constructor, getter, setter, or helper method. For the presentation, use the at-a-glance diagram first, then zoom into the detailed view that supports the point you are explaining.

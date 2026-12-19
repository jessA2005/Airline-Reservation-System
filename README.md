# Airline System UML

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
```

## JavaFX UI and controller UML

The first diagram shows the backend/domain layer. This diagram shows the UI entry point, navigation, and controller methods that connect UI actions to backend services. Controller methods that are UI callbacks or data providers are included; constructors and simple field accessors are omitted.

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
    class SearchFlightsView
    class SelectSeatView
    class MyBookingsView
    class ProfileView

    Main ..> AppContext : creates
    Main ..> SceneNavigator : starts UI
    Main ..> AirlineSystem : seeds demo data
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
    LoginController ..> UserManager : authenticates
    SignupController ..> UserManager : registers
    PassengerController ..> SceneNavigator : navigates
    PassengerController ..> AirlineSystem : accesses workflows
    SearchFlightsController ..> AirlineSystem : searches flights and seats
    SelectSeatController ..> AirlineSystem : books and prices
    MyBookingsController ..> AirlineSystem : manages bookings, payment, tickets
    AdminController ..> AirlineSystem : accesses managers
```

The diagrams are an architectural overview, not a generated API reference. The earlier domain diagram also omits some constructors, getters, setters, and small helper methods; it was not a complete list of every method in every class.

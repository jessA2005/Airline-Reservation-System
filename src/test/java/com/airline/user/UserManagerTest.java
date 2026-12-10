package com.airline.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserManagerTest {
    private UserManager manager;

    @BeforeEach
    void setUp() {
        manager = new UserManager();
    }

    @Test
    void registersAndFindsUserAndReturnsSuccessMessage() {
        User user = passenger("someone@example.com");

        assertEquals("User registered Successfully", manager.registerUser(user));
        assertSame(user, manager.findUser(user.getUserId()));
        assertEquals(1, manager.getAllUsers().size());
    }

    @Test
    void rejectsNullAndDuplicateRegistration() {
        User user = passenger("someone@example.com");
        assertThrows(IllegalArgumentException.class, () -> manager.registerUser(null));
        manager.registerUser(user);
        assertThrows(IllegalArgumentException.class, () -> manager.registerUser(user));
    }

    @Test
    void rejectsDuplicateEmailRegardlessOfCase() {
        manager.registerUser(passenger("someone@example.com"));
        assertThrows(IllegalArgumentException.class,
                () -> manager.registerUser(passenger("SOMEONE@example.com")));
    }

    @Test
    void authenticationMatchesEmailWithoutCaseSensitivity() {
        User user = passenger("someone@example.com");
        manager.registerUser(user);

        assertSame(user, manager.authenticate("SOMEONE@EXAMPLE.COM", "secret"));
        assertTrue(user.isLoggedIn());
    }

    @Test
    void failedAuthenticationReturnsNullAndDoesNotLogIn() {
        User user = passenger("someone@example.com");
        manager.registerUser(user);

        assertNull(manager.authenticate("someone@example.com", "wrong"));
        assertNull(manager.authenticate("missing@example.com", "secret"));
        assertFalse(user.isLoggedIn());
    }

    @Test
    void rejectsMissingOrMalformedAuthenticationInput() {
        assertThrows(IllegalArgumentException.class, () -> manager.authenticate(null, "secret"));
        assertThrows(IllegalArgumentException.class, () -> manager.authenticate("bad-email", "secret"));
        assertThrows(IllegalArgumentException.class, () -> manager.authenticate("someone@example.com", null));
        assertThrows(IllegalArgumentException.class, () -> manager.authenticate("someone@example.com", "  "));
    }

    @Test
    void authenticatingAlreadyLoggedInUserFails() {
        manager.registerUser(passenger("someone@example.com"));
        manager.authenticate("someone@example.com", "secret");

        assertThrows(IllegalStateException.class,
                () -> manager.authenticate("someone@example.com", "secret"));
    }

    @Test
    void removesUserAndReturnsFalseWhenMissing() {
        User user = passenger("someone@example.com");
        manager.registerUser(user);

        assertTrue(manager.removeUser(user.getUserId()));
        assertNull(manager.findUser(user.getUserId()));
        assertFalse(manager.removeUser(user.getUserId()));
    }

    @Test
    void validatesIdsAndReturnsImmutable() {
        User user = passenger("someone@example.com");
        manager.registerUser(user);

        assertThrows(IllegalArgumentException.class, () -> manager.findUser(0));
        assertThrows(UnsupportedOperationException.class,
                () -> manager.getAllUsers().clear());
    }

    @Test
    void userLoginAndLogoutEnforceStateTransition() {
        User user = passenger("someone@example.com");

        assertThrows(IllegalStateException.class, user::logout);
        user.login();
        assertTrue(user.isLoggedIn());
        assertThrows(IllegalStateException.class, user::login);
        user.logout();
        assertFalse(user.isLoggedIn());
    }

    @Test
    void frequentFlyerPointsAndAddRedeemAndRejectInvalidAmounts() {
        FrequentFlyerPassenger passenger = new FrequentFlyerPassenger("Flyer", "flyer@example.com", "secret", "P1234567", "+201001234567", 20, "Gold");

        passenger.addPoints(5);
        assertEquals(25, passenger.getLoyaltyPoints());
        passenger.redeemPoints(10);
        assertEquals(15, passenger.getLoyaltyPoints());
        passenger.redeemPoints(100);
        assertEquals(15, passenger.getLoyaltyPoints());
        assertThrows(IllegalArgumentException.class, () -> passenger.addPoints(0));
        assertThrows(IllegalArgumentException.class, () -> passenger.redeemPoints(-1));
    }

    private static Passenger passenger(String email) {
        String passport = ("P" + email.replaceAll("[^A-Za-z0-9]", ""));
        passport = passport.substring(0, Math.min(20, passport.length()));
        return new StandardPassenger("Passenger", email, "secret", passport, "+20 100 123 4567");
    }
}

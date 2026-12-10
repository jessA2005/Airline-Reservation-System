package com.airline.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PassengerValidationTest {

    @Test
    void rejectsMissingOrObviouslyInvalidPassportNumbers() {
        assertThrows(IllegalArgumentException.class, () -> passenger("", "+201001234567"));
        assertThrows(IllegalArgumentException.class, () -> passenger("123", "+201001234567"));
        assertThrows(IllegalArgumentException.class, () -> passenger("P-12345", "+201001234567"));
        assertThrows(IllegalArgumentException.class,
                () -> passenger("P".repeat(21), "+201001234567"));
    }

    @Test
    void acceptsTrimmedAlphanumericPassportNumber() {
        Passenger passenger = passenger("  AB123456  ", "+20 100 123 4567");

        assertEquals("AB123456", passenger.getPassportNumber());
    }

    @Test
    void rejectsMissingOrOutOfRangePhoneNumbers() {
        assertThrows(IllegalArgumentException.class, () -> passenger("AB123456", ""));
        assertThrows(IllegalArgumentException.class, () -> passenger("AB123456", "123"));
        assertThrows(IllegalArgumentException.class, () -> passenger("AB123456", "+1234567890123456"));
        assertThrows(IllegalArgumentException.class, () -> passenger("AB123456", "++201001234567"));
    }

    @Test
    void acceptsInternationalPhoneWithCommonFormatting() {
        Passenger passenger = passenger("AB123456", "+20 (100) 123-4567");

        assertEquals("+20 (100) 123-4567", passenger.getPhoneNumber());
    }

    private static Passenger passenger(String passport, String phone) {
        return new StandardPassenger("Test User", "test@example.com", "password123", passport, phone);
    }
}

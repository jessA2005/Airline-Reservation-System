package com.airline.user;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserPasswordTest {

    @Test
    void storesBcryptHash() throws ReflectiveOperationException {
        String plainPassword = "correct horse battery staple";
        User user = passenger(plainPassword);

        String storedHash = storedHash(user);

        assertNotEquals(plainPassword, storedHash);
        assertTrue(storedHash.startsWith("$2a$12$"));
        assertTrue(user.passwordMatches(plainPassword));
    }

    @Test
    void generatesDifferentSaltedHashesForSamePassword() throws ReflectiveOperationException {
        User first = passenger("same-password");
        User second = passenger("same-password");

        assertNotEquals(storedHash(first), storedHash(second));
        assertTrue(first.passwordMatches("same-password"));
        assertTrue(second.passwordMatches("same-password"));
    }

    @Test
    void verifiesOnlyTheCorrectPassword() {
        User user = passenger("correct-password");

        assertTrue(user.passwordMatches("correct-password"));
        assertFalse(user.passwordMatches("incorrect-password"));
        assertFalse(user.passwordMatches(null));
        assertFalse(user.passwordMatches("correct-password" + "x".repeat(72)));
    }

    @Test
    void enforcesBcryptLimitUsingUtf8ByteLength() {
        String maximumLengthPassword = "é".repeat(36); // 72 UTF-8 bytes
        assertDoesNotThrow(() -> passenger(maximumLengthPassword));

        String tooLongPassword = "é".repeat(37); // 74 UTF-8 bytes
        assertThrows(IllegalArgumentException.class, () -> passenger(tooLongPassword));
    }

    @Test
    void rejectsBlankPasswordsAtRegistration() {
        assertThrows(IllegalArgumentException.class, () -> passenger(""));
        assertThrows(IllegalArgumentException.class, () -> passenger("   "));
        assertThrows(IllegalArgumentException.class, () -> passenger("12345"));
        assertDoesNotThrow(() -> passenger("123456"));
    }

    private static String storedHash(User user) throws ReflectiveOperationException {
        Field hashField = User.class.getDeclaredField("passwordHash");
        hashField.setAccessible(true);
        return (String) hashField.get(user);
    }

    private static User passenger(String password) {
        return new StandardPassenger(
                "Test User", "password-test@example.com", password, "P1234567", "+20 100 123 4567");
    }
}

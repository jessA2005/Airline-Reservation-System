package com.airline.user;

import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;

public abstract class User {

    private static final int HASH_COST = 12;
    private static final int MIN_PASS_LENGTH = 6;
    private static final int MAX_PASS_BYTES = 72;

    protected int userId;
    private static int usercount = 1;
    protected String name;
    protected String email;
    private final String passwordHash;
    protected boolean isLoggedIn;

    public User(String name, String email, String password) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@") || email.contains(" ")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (password.length() < MIN_PASS_LENGTH) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASS_BYTES) {
            throw new IllegalArgumentException("Password cannot exceed 72 UTF-8 bytes when using BCrypt.");
        }

        this.userId = usercount++;
        this.name = name;
        this.email = email.trim();
        this.passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(HASH_COST));
        this.isLoggedIn = false;
    }

    public void login() {
        if (isLoggedIn) {
            throw new IllegalStateException(name + " is already logged in.");
        }
        isLoggedIn = true;
    }

    public void logout() {
        if (!isLoggedIn) {
            throw new IllegalStateException(name + " is not logged in.");
        }

        isLoggedIn = false;
    }

    public String getProfile() {

        return "-ID: " + userId + "\n-Name: " + name + "\n-Email: " + email;

    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** Used by UserManager, we check candidate password against the stored hash. */
    boolean passwordMatches(String candidate) {
        return candidate != null
                && candidate.getBytes(StandardCharsets.UTF_8).length <= MAX_PASS_BYTES
                && BCrypt.checkpw(candidate, passwordHash);
    }
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
}

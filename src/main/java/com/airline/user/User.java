package com.airline.user;

public abstract class User {

    protected int userId;
    private static int usercount = 1;
    protected String name;
    protected String email;
    protected String password;
    protected boolean isLoggedIn;

    public User(String name, String email, String password) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@") || email.contains(" ")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        this.userId = usercount++;
        this.name = name;
        this.email = email;
        this.password = password;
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

    public String getName() {
        return name;
    }

    public int getUserId() {
        return userId;
    }

    public String getemail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
}

package com.airline.user;

import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private List<User> users = new ArrayList<User>();

    public String registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (findUser(user.getUserId()) != null) {
            throw new IllegalArgumentException("User with ID " + user.getUserId() + " already exists.");
        }
        for (User u : users) {
            if (u.getemail() != null && u.getemail().equals(user.getemail())) {
                throw new IllegalArgumentException("User with email " + user.getemail() + " already exists.");
            }
        }

        users.add(user);
        return "User registered Successfully";
    }

    public User authenticate(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your email.");
        }
        if (!email.contains("@") || email.contains(" ")) {
            throw new IllegalArgumentException("Invalid Email format.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your password.");
        }

        for (User user : users) {
            if (
                user != null
                && user.getPassword() != null
                && user.getemail() != null
                && user.getPassword().equals(password)
                && user.getemail().equals(email)) {
                    user.login();
                    return user;
            }
        }
        return null;
    }

    public User findUser(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }

        for (User user : users) {
            if (user != null && user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    public boolean removeUser(int userId) {
        User userToRemove = findUser(userId);

        if (userToRemove != null) {
            users.remove(userToRemove);
            return true;
        }
        return false;
    }

    public String displayUsers() {
        if (users.isEmpty()) {
            return "No users registered in the system.";
        }

        StringBuilder sb = new StringBuilder();
        for (User user : users) {
            if (user == null) {
                continue;
            }
            if (user instanceof Passenger) {
                sb.append(((Passenger) user).displayInfo());
            } else {
                sb.append("Admin: ").append(user.getProfile());
            }
            sb.append("\n----------------------\n");
        }

        return sb.toString();
    }
}
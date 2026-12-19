package com.airline.user;

import com.airline.user.repository.InMemoryUserRepository;
import com.airline.user.repository.UserRepository;
import java.util.List;

public class UserManager {

    private final UserRepository repository;

    public UserManager() {
        this(new InMemoryUserRepository());
    }

    public UserManager(UserRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("UserRepository cannot be null.");
        }
        this.repository = repository;
    }

    public String registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (findUser(user.getUserId()) != null) {
            throw new IllegalArgumentException("User with ID " + user.getUserId() + " already exists.");
        }
        if (repository.findByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("User with email " + user.getEmail() + " already exists.");
        }

        repository.save(user);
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

        User user = repository.findByEmail(email);
        if (user != null && user.passwordMatches(password)) {
            user.login();
            return user;
        }
        return null;
    }

    public User findUser(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }

        return repository.findById(userId);
    }

    public boolean removeUser(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        return repository.deleteById(userId);
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    @Deprecated
    public String displayUsers() {
        List<User> allUsers = repository.findAll();
        if (allUsers.isEmpty()) {
            return "No users registered in the system.";
        }

        StringBuilder sb = new StringBuilder();
        for (User user : allUsers) {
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

package com.airline.user.repository;

import com.airline.user.User;
import java.util.ArrayList;
import java.util.List;

public class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>();

    @Override
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        users.add(user);
    }

    @Override
    public User findById(int userId) {
        for (User user : users) {
            if (user != null && user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    @Override
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmedEmail = email.trim();
        for (User user : users) {
            if (user != null && user.getEmail() != null
                    && user.getEmail().equalsIgnoreCase(trimmedEmail)) {
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean deleteById(int userId) {
        User userToRemove = findById(userId);
        if (userToRemove != null) {
            users.remove(userToRemove);
            return true;
        }
        return false;
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(users);
    }
}

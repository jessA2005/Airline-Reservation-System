package com.airline.user.repository;

import com.airline.user.User;
import java.util.List;

public interface UserRepository {

    void save(User user);
    User findById(int userId);
    User findByEmail(String email);
    boolean deleteById(int userId);
    List<User> findAll();
}

package com.airline.service;

import com.airline.dao.UserDao;
import com.airline.model.User;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public boolean adminExists() throws SQLException {
        return userDao.adminExists();
    }

    public void register(String username, String password, String role) throws SQLException {
        userDao.create(username, PasswordHasher.hash(password), role);
    }

    public Optional<User> login(String username, String password) throws SQLException {
        return userDao.findByUsername(username)
                .filter(stored -> PasswordHasher.matches(password, stored.passwordHash()))
                .map(stored -> new User(stored.id(), stored.username(), stored.role()));
    }
}

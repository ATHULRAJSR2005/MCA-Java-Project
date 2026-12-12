package com.courier.service;

import com.courier.db.DBConnection;
import com.courier.db.PasswordUtil;
import com.courier.exception.InvalidInputException;
import com.courier.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** MySQL-backed authentication service. Public registration creates customers only. */
public class AuthServiceImpl implements AuthOperations {
    private static final AuthServiceImpl INSTANCE = new AuthServiceImpl();
    private volatile User currentUser;

    public AuthServiceImpl() {}
    public static AuthServiceImpl getInstance() { return INSTANCE; }

    @Override
    public synchronized void registerUser(User user) throws InvalidInputException {
        if (user == null) throw new InvalidInputException("User cannot be null.");
        if (!user.isValidUsername()) throw new InvalidInputException(
                "Invalid username. Use 4-20 characters: letters, numbers, underscore.");
        if (!user.isValidPassword()) throw new InvalidInputException(
                "Password must be at least 6 characters.");
        String sql = "INSERT INTO users(username,password_hash,role) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername().trim());
            ps.setString(2, PasswordUtil.hash(user.getPassword()));
            ps.setString(3, User.ROLE_CUSTOMER);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) throw new InvalidInputException(
                    "Username already exists. Choose another.");
            throw new InvalidInputException("Database error while registering. Check MySQL is running.");
        }
    }

    @Override
    public synchronized User login(String username, String password) throws InvalidInputException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            throw new InvalidInputException("Username and password cannot be empty.");
        String sql = "SELECT username,password_hash,role FROM users WHERE username=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password_hash")))
                    throw new InvalidInputException("Invalid username or password.");
                currentUser = new User(rs.getString("username"), password, rs.getString("role"));
                return currentUser;
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database connection failed: " + e.getMessage());
        }
    }

    @Override public synchronized void logout() { currentUser = null; }
    @Override public synchronized boolean isLoggedIn() { return currentUser != null; }
    @Override public synchronized User getCurrentUser() { return currentUser; }

    @Override
    public synchronized List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT username,role FROM users ORDER BY username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(new User(rs.getString("username"), "", rs.getString("role")));
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load users from database.", e);
        }
        return users;
    }
}

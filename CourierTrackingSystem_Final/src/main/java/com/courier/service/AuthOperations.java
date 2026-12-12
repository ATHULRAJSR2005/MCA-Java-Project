package com.courier.service;

import com.courier.exception.InvalidInputException;
import com.courier.model.User;

import java.util.List;

public interface AuthOperations {

    void registerUser(User user) throws InvalidInputException;

    User login(String username, String password) throws InvalidInputException;

    void logout();

    boolean isLoggedIn();

    User getCurrentUser();

    List<User> getAllUsers();
}

package com.courier.model;


public class User {

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_ADMIN = "ADMIN";

    private String username;
    private String password;
    private String role;

    public User() {
    }

    public User(String username, String password) {
        this(username, password, ROLE_CUSTOMER);
    }

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role == null || role.trim().isEmpty()
                ? ROLE_CUSTOMER
                : role.trim().toUpperCase();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role == null || role.trim().isEmpty()
                ? ROLE_CUSTOMER
                : role.trim().toUpperCase();
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public boolean isCustomer() {
        return ROLE_CUSTOMER.equals(role);
    }

    public boolean isValidUsername() {
        return username != null
                && username.trim().matches("^[a-zA-Z0-9_]{4,20}$");
    }

    public boolean isValidPassword() {
        return password != null && password.length() >= 6;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', role='" + role + "'}";
    }
}

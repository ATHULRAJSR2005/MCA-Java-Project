
package com.courier.main;

import com.courier.exception.InvalidInputException;
import com.courier.model.Courier;
import com.courier.model.User;
import com.courier.service.AuthOperations;
import com.courier.service.AuthServiceImpl;
import com.courier.service.CourierOperations;
import com.courier.service.CourierServiceImpl;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {
        AuthOperations authService = new AuthServiceImpl();
        CourierOperations courierService = new CourierServiceImpl();
        Scanner sc = new Scanner(System.in);

        System.out.println("Default admin account: admin / admin123\n");

        boolean appRunning = true;

        while (appRunning) {
            if (!authService.isLoggedIn()) {
                appRunning = showAuthMenu(sc, authService);
            } else {
                showCourierMenu(sc, authService, courierService);
            }
        }

        sc.close();
    }

    private static boolean showAuthMenu(
            Scanner sc, AuthOperations authService) {

        System.out.println("===== Login Required =====");
        System.out.println("1. Login");
        System.out.println("2. Register New Customer Account");
        System.out.println("3. Exit");
        System.out.print("Enter choice: ");

        String input = sc.nextLine().trim();

        switch (input) {
            case "1":
                login(sc, authService);
                return true;
            case "2":
                registerUser(sc, authService);
                return true;
            case "3":
                System.out.println("Goodbye!");
                return false;
            default:
                System.out.println("Invalid choice. Please select 1-3.\n");
                return true;
        }
    }

    private static void login(Scanner sc, AuthOperations authService) {
        try {
            System.out.print("Username: ");
            String username = sc.nextLine().trim();

            System.out.print("Password: ");
            String password = sc.nextLine();

            User user = authService.login(username, password);

            System.out.println(
                    "Login successful. Welcome, " + user.getUsername()
                            + " (" + user.getRole() + ")!\n"
            );

        } catch (InvalidInputException e) {
            System.out.println("Login failed: " + e.getMessage() + "\n");
        }
    }

    private static void registerUser(
            Scanner sc, AuthOperations authService) {

        try {
            System.out.print("Choose a username (4-20 chars): ");
            String username = sc.nextLine().trim();

            System.out.print("Choose a password (min 6 chars): ");
            String password = sc.nextLine();

            authService.registerUser(new User(username, password));

            System.out.println(
                    "Customer account created successfully. You can now log in.\n"
            );

        } catch (InvalidInputException e) {
            System.out.println(
                    "Registration failed: " + e.getMessage() + "\n"
            );
        }
    }

    private static void showCourierMenu(
            Scanner sc,
            AuthOperations authService,
            CourierOperations courierService) {

        User user = authService.getCurrentUser();

        System.out.println(
                "===== Courier Tracking System ====="
                        + " (" + user.getUsername() + " - " + user.getRole() + ")"
        );

        if (user.isAdmin()) {
            System.out.println("1. Update Courier Status");
            System.out.println("2. Track Courier");
            System.out.println("3. Logout");
        } else {
            System.out.println("1. Register New Courier");
            System.out.println("2. Track Courier");
            System.out.println("3. Logout");
        }

        System.out.print("Enter choice: ");

        int choice;

        try {
            choice = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.\n");
            return;
        }

        if (choice == 3) {
            authService.logout();
            System.out.println("Logged out successfully.\n");
            return;
        }

        if (choice == 1 && user.isCustomer()) {
            registerCourier(sc, courierService, user);
        } else if (choice == 1 && user.isAdmin()) {
            updateStatus(sc, courierService);
        } else if (choice == 2) {
            trackCourier(sc, courierService);
        } else {
            System.out.println("Invalid menu choice.\n");
        }
    }

    private static void registerCourier(
            Scanner sc,
            CourierOperations service,
            User user) {

        try {
            System.out.print("Tracking ID (format CTSxxxxxx): ");
            String trackingId = sc.nextLine().trim();

            System.out.print("Sender Name: ");
            String senderName = sc.nextLine().trim();

            System.out.print("Sender Address: ");
            String senderAddress = sc.nextLine().trim();

            System.out.print("Receiver Name: ");
            String receiverName = sc.nextLine().trim();

            System.out.print("Receiver Address: ");
            String receiverAddress = sc.nextLine().trim();

            System.out.print("Package Weight (kg): ");
            double weight = Double.parseDouble(sc.nextLine().trim());

            Courier courier = new Courier(
                    trackingId,
                    senderName,
                    senderAddress,
                    receiverName,
                    receiverAddress,
                    weight
            );

            courier.setOwnerUsername(user.getUsername());

            service.registerCourier(courier);

            System.out.println(
                    "Courier registered successfully!\n" + courier + "\n"
            );

        } catch (NumberFormatException e) {
            System.out.println("Error: Weight must be a valid number.\n");
        } catch (InvalidInputException e) {
            System.out.println(
                    "Registration failed: " + e.getMessage() + "\n"
            );
        }
    }

    private static void updateStatus(
            Scanner sc, CourierOperations service) {

        try {
            System.out.print("Tracking ID: ");
            String trackingId = sc.nextLine().trim();

            System.out.print(
                    "New Status (Booked/In Transit/Out for Delivery/"
                            + "Delivered/Cancelled): "
            );

            String status = sc.nextLine().trim();

            service.updateStatus(trackingId, status);

            System.out.println("Status updated successfully!\n");

        } catch (InvalidInputException e) {
            System.out.println(
                    "Update failed: " + e.getMessage() + "\n"
            );
        }
    }

    private static void trackCourier(
            Scanner sc, CourierOperations service) {

        try {
            System.out.print("Enter Tracking ID: ");
            String trackingId = sc.nextLine().trim();

            Courier courier = service.trackCourier(trackingId);

            System.out.println(
                    "Courier Found:\n" + courier + "\n"
            );

        } catch (InvalidInputException e) {
            System.out.println(
                    "Tracking failed: " + e.getMessage() + "\n"
            );
        }
    }
}

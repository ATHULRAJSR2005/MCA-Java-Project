package com.courier.web;

import com.courier.exception.InvalidInputException;
import com.courier.model.Courier;
import com.courier.model.User;
import com.courier.service.CourierServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/courier")
public class CourierServlet extends HttpServlet {

    private final CourierServiceImpl service = CourierServiceImpl.getInstance();

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("user");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        HttpSession session = request.getSession();

        try {
            if ("register".equals(action)) {

                // Only admins can create courier records.
                if (!user.isAdmin()) {
                    session.setAttribute(
                            "error",
                            "Only an admin can create courier records."
                    );
                } else {
                    registerCourier(request);
                    session.setAttribute(
                            "message",
                            "Courier created successfully."
                    );
                }

            } else if ("update".equals(action)) {

                // Only admins can change courier status.
                if (!user.isAdmin()) {
                    session.setAttribute(
                            "error",
                            "Only an admin can update courier status."
                    );
                } else {
                    service.updateStatus(
                            request.getParameter("trackingId"),
                            request.getParameter("status")
                    );
                    session.setAttribute(
                            "message",
                            "Courier status updated successfully."
                    );
                }

            } else if ("delete".equals(action)) {
                if (!user.isAdmin()) {
                    session.setAttribute("error", "Only an admin can delete courier records.");
                } else {
                    service.deleteCourier(request.getParameter("trackingId"));
                    session.setAttribute("message", "Courier record deleted successfully.");
                }

            } else if ("track".equals(action)) {

                Courier courier = service.trackCourier(
                        request.getParameter("trackingId")
                );
                session.setAttribute("trackedCourier", courier);

            } else {
                session.setAttribute("error", "Invalid courier action.");
            }

        } catch (NumberFormatException e) {
            session.setAttribute(
                    "error",
                    "Package weight must be a valid number."
            );
        } catch (InvalidInputException e) {
            session.setAttribute("error", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void registerCourier(HttpServletRequest request)
            throws InvalidInputException {

        String weightText = request.getParameter("packageWeight");

        if (weightText == null || weightText.trim().isEmpty()) {
            throw new InvalidInputException("Package weight is required.");
        }

        double weight = Double.parseDouble(weightText);

        Courier courier = new Courier(
                request.getParameter("trackingId"),
                request.getParameter("senderName"),
                request.getParameter("senderAddress"),
                request.getParameter("receiverName"),
                request.getParameter("receiverAddress"),
                weight
        );

        // Admin-created courier records are not owned by a customer.
        courier.setOwnerUsername("ADMIN");

        service.registerCourier(courier);
    }
}

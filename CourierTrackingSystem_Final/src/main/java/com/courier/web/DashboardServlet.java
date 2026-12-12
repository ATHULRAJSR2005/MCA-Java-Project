package com.courier.web;

import com.courier.model.User;
import com.courier.service.CourierServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final CourierServiceImpl courierService = CourierServiceImpl.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        if (user.isAdmin()) {
            request.setAttribute("couriers", courierService.getAllCouriers());
            request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        }
    }
}

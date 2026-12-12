package com.courier.web;

import com.courier.exception.InvalidInputException;
import com.courier.model.User;
import com.courier.service.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthServiceImpl authService = AuthServiceImpl.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (username == null || password == null || confirmPassword == null
                || !password.equals(confirmPassword)) {
            request.setAttribute("error",
                    "Please enter valid details and matching passwords.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        try {
            // Public registration always creates a CUSTOMER.
            authService.registerUser(new User(username.trim(), password));
            response.sendRedirect(
                    request.getContextPath() + "/login?registered=true");
        } catch (InvalidInputException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}

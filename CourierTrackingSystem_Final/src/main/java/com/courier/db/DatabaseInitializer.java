package com.courier.db;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;

/** Initializes and verifies the database when Tomcat deploys the application. */
@WebListener
public class DatabaseInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        try (Connection ignored = DBConnection.getConnection()) {
            event.getServletContext().log(
                    "Courier Tracking System: MySQL connection and schema initialization succeeded.");
        } catch (Exception e) {
            event.getServletContext().log(
                    "Courier Tracking System: MySQL initialization failed: " + e.getMessage(), e);
        }
    }
}

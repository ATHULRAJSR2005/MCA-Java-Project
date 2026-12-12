Courier Tracking System - Phase 3 & Phase 4
================================================

Phase 3 - Web Interface
-----------------------
- login.jsp and register.jsp provide HTML forms.
- css/style.css provides the interface and dashboard tables.
- js/script.js performs client-side validation.
- Public registration creates CUSTOMER accounts only.

Phase 4 - Server-Side Integration
----------------------------------
- LoginServlet authenticates users.
- RegisterServlet creates CUSTOMER accounts.
- DashboardServlet redirects by role.
- HttpSession stores the logged-in user.
- Customer dashboard:
    * Create Courier
    * Track own Courier
    * View My Couriers
    * Logout
- Admin dashboard:
    * View all customers
    * View all couriers
    * Track any courier
    * Update courier status
    * Logout
- CourierServlet enforces role permissions on the server.
- LogoutServlet invalidates the HttpSession.

Default administrator:
    username: admin
    password: admin123

Important:
----------
This project still uses HashMap/ConcurrentHashMap in memory.
Users and courier records reset when the application/server restarts.
No database has been added.

Run:
----
Requirements:
- JDK 11 or later
- Maven
- Apache Tomcat 10.1+

Build:
    mvn clean package

WAR:
    target/CourierTrackingSystem.war

Open:
    http://localhost:8080/CourierTrackingSystem/

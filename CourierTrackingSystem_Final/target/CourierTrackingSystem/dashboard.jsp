<%@ page import="com.courier.model.User" %>
<%@ page import="com.courier.model.Courier" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect("login"); return; }
    if (user.isAdmin()) { response.sendRedirect("dashboard"); return; }

    String message = (String) session.getAttribute("message");
    String error = (String) session.getAttribute("error");
    Courier tracked = (Courier) session.getAttribute("trackedCourier");
    session.removeAttribute("message");
    session.removeAttribute("error");
    session.removeAttribute("trackedCourier");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Track Courier | Courier Tracking System</title>
    <link rel="icon" href="${pageContext.request.contextPath}/images/logo.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="topbar">
        <a class="brand" href="#"><img src="${pageContext.request.contextPath}/images/logo.svg" alt="Courier Tracking System"></a>
        <a class="btn danger" href="logout">Logout</a>
    </div>

    <div class="card hero">
        <div class="hero-content">
            <span class="badge">CUSTOMER PORTAL</span>
            <h1>Track your courier in seconds.</h1>
            <p>Welcome, <b><%= user.getUsername() %></b>. Enter your tracking ID below to view the latest delivery information.</p>
        </div>
    </div>

    <% if (message != null) { %><div class="notice success"><%= message %></div><% } %>
    <% if (error != null) { %><div class="notice error"><%= error %></div><% } %>

    <div class="card">
        <div class="icon-box">⌖</div>
        <h2>Track Courier</h2>
        <p class="small">Use the courier tracking ID provided to you.</p>
        <form method="post" action="courier">
            <input type="hidden" name="action" value="track">
            <div class="track-form">
                <div class="field">
                    <label for="trackingId">Tracking ID</label>
                    <input id="trackingId" name="trackingId" placeholder="Example: CTS100234" maxlength="9" required>
                </div>
                <button type="submit">Track Now</button>
            </div>
        </form>

        <% if (tracked != null) { %>
        <div class="result">
            <h3>Courier Found</h3>
            <p class="small">Latest information for <b><%= tracked.getTrackingId() %></b></p>
            <div class="result-grid">
                <div class="detail"><span>Tracking ID</span><b><%= tracked.getTrackingId() %></b></div>
                <div class="detail"><span>Status</span><span class="status"><%= tracked.getStatus() %></span></div>
                <div class="detail"><span>Sender</span><b><%= tracked.getSenderName() %></b></div>
                <div class="detail"><span>Receiver</span><b><%= tracked.getReceiverName() %></b></div>
                <div class="detail"><span>Package Weight</span><b><%= tracked.getPackageWeight() %> kg</b></div>
            </div>
        </div>
        <% } %>
    </div>

    <div class="footer">Courier Tracking System • Customer Tracking Portal</div>
</div>
</body>
</html>

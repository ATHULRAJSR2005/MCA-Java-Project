<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Courier Tracking System</title>
    <link rel="icon" href="${pageContext.request.contextPath}/images/logo.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=6">
</head>
<body class="courier-login-body">
<div class="courier-login-layout">
    <section class="courier-visual">
        <a class="courier-visual-brand" href="index.jsp"><img src="${pageContext.request.contextPath}/images/logo.svg" alt="Courier Tracking System"></a>
        <div class="courier-visual-copy">
            <span class="courier-eyebrow">SMART • SECURE • ON TIME</span>
            <h1>Every delivery.<br><span>One clear journey.</span></h1>
            <p>Manage shipments, follow parcel progress, and keep every delivery moving with confidence.</p>
        </div>
        <img class="courier-hero-art" src="${pageContext.request.contextPath}/images/courier-delivery.svg" alt="Courier van delivering a parcel">
        <div class="courier-benefits">
            <div><span>✓</span><section><b>Live shipment updates</b><small>Know where your parcel stands</small></section></div>
            <div><span>✓</span><section><b>Reliable delivery management</b><small>One place for your courier records</small></section></div>
        </div>
    </section>
    <main class="courier-login-main">
        <div class="courier-login-card">
            <div class="courier-mobile-logo"><img src="${pageContext.request.contextPath}/images/logo.svg" alt="Courier Tracking System"></div>
            <div class="courier-login-heading"><span class="courier-mini-icon">↗</span><h2>Welcome back</h2><p>Sign in to continue to your dashboard.</p></div>
            <% if ("true".equals(request.getParameter("registered"))) { %><div class="notice success">Registration successful. Please log in.</div><% } %>
            <% if ("true".equals(request.getParameter("logout"))) { %><div class="notice success">You have been logged out successfully.</div><% } %>
            <% if (request.getAttribute("error") != null) { %><div class="notice error"><%= request.getAttribute("error") %></div><% } %>
            <form method="post" action="login" onsubmit="return validateLoginForm();">
                <label>Login as</label>
                <div class="role-options">
                    <label class="role-option"><input type="radio" name="role" value="CUSTOMER" checked><span class="role-box"><span class="role-icon">👤</span><span><strong>Customer</strong><small>Track your parcel</small></span></span></label>
                    <label class="role-option"><input type="radio" name="role" value="ADMIN"><span class="role-box"><span class="role-icon">🛡️</span><span><strong>Administrator</strong><small>Manage deliveries</small></span></span></label>
                </div>
                <label for="username">Username</label><input id="username" name="username" type="text" maxlength="20" placeholder="Enter your username" autocomplete="username" required>
                <label for="password">Password</label><input id="password" name="password" type="password" placeholder="Enter your password" autocomplete="current-password" required>
                <button class="login-button" type="submit">Sign in securely <span>→</span></button>
            </form>
            <div class="courier-login-footer"><p>New customer? <a href="register">Create an account</a></p><p class="admin-hint">Demo administrator: <b>admin / admin123</b></p></div>
            <div class="courier-trust"><span>🔒</span> Your account details stay protected</div>
        </div>
        <div class="courier-bottom-art"><img src="${pageContext.request.contextPath}/images/parcel-box.svg" alt="Parcel box"><span>From pickup to doorstep,<br><b>we keep it moving.</b></span></div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/js/script.js?v=6"></script>
</body>
</html>

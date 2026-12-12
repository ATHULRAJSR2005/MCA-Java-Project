<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register | Courier Tracking System</title>
    <link rel="icon" href="${pageContext.request.contextPath}/images/logo.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-page">
    <div class="card auth-card">
        <div class="auth-brand"><img src="${pageContext.request.contextPath}/images/logo.svg" alt="Courier Tracking System"></div>
        <div class="auth-header">
            <h1>Create Account</h1>
            <p>Register as a customer to track your courier.</p>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="notice error"><%= request.getAttribute("error") %></div>
        <% } %>

        <form method="post" action="register" onsubmit="return validateRegisterForm();">
            <label for="username">Username</label>
            <input id="username" name="username" type="text" maxlength="20" placeholder="Choose a username" required>

            <label for="password">Password</label>
            <input id="password" name="password" type="password" placeholder="Minimum 6 characters" required>

            <label for="confirmPassword">Confirm Password</label>
            <input id="confirmPassword" name="confirmPassword" type="password" placeholder="Re-enter your password" required>

            <input type="hidden" id="userDataJson" name="userDataJson">
            <button type="submit" style="width:100%;">Create Account</button>
        </form>

        <div class="divider"></div>
        <div class="auth-footer">Already have an account? <a href="login">Back to Login</a></div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>

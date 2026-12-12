function validateLoginForm() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    if (username === "" || password === "") {
        alert("Username and password are required.");
        return false;
    }
    if (!/^[A-Za-z0-9_]{4,20}$/.test(username)) {
        alert("Username must be 4-20 characters using letters, numbers or underscore.");
        return false;
    }
    return true;
}

function validateRegisterForm() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (!username || !password || !confirmPassword) {
        alert("All fields are required.");
        return false;
    }
    if (!/^[A-Za-z0-9_]{4,20}$/.test(username)) {
        alert("Username must be 4-20 characters using letters, numbers or underscore.");
        return false;
    }
    if (password.length < 6) {
        alert("Password must be at least 6 characters.");
        return false;
    }
    if (password !== confirmPassword) {
        alert("Passwords do not match.");
        return false;
    }

    // Phase 3: simple JSON representation of user data.
    const userData = {
        username: username,
        passwordLength: password.length
    };
    document.getElementById("userDataJson").value = JSON.stringify(userData);
    return true;
}

function validateCourierForm() {
    const weight = parseFloat(document.getElementById("packageWeight").value);
    if (!/^CTS[0-9]{6}$/.test(document.getElementById("trackingId").value.trim())) {
        alert("Tracking ID must be like CTS100234.");
        return false;
    }
    if (isNaN(weight) || weight <= 0 || weight > 50) {
        alert("Package weight must be between 0 and 50 kg.");
        return false;
    }
    return true;
}

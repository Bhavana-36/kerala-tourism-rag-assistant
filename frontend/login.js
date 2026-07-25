const form = document.getElementById("loginForm");
const errorMsg = document.getElementById("errorMsg");
const showPassword = document.getElementById("showPassword");
const password = document.getElementById("password");

// Show password toggle
showPassword.addEventListener("change", () => {
    password.type = showPassword.checked ? "text" : "password";
});

// Login API
form.addEventListener("submit", async function (e) {
    e.preventDefault();

    const userEmail = document.getElementById("email").value;
    const userPassword = password.value;

    try {
        const response = await fetch("http://localhost:8080/login", {  // ✅ common login
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ userEmail, userPassword }) // ✅ match backend bean
        });

        if (response.ok) {
            const data = await response.json();

            // ✅ store token & user
            localStorage.setItem("token", data.token);
            localStorage.setItem("user", JSON.stringify(data));

            // ✅ role-based redirect
            if (data.role === "ADMIN") {
                window.location.href = "admin-dashboard.html";
            } else {
                window.location.href = "home.html";
            }

        } else {
            const error = await response.text();
            errorMsg.textContent = error;
        }

    } catch (err) {
        errorMsg.textContent = "Server error. Try again!";
    }
});
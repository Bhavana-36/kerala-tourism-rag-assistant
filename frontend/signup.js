const form = document.getElementById("signupForm");
const message = document.getElementById("message");

form.addEventListener("submit", async function(e) {
    e.preventDefault();

    const data = {
        userName: document.getElementById("name").value,
        userEmail: document.getElementById("email").value,
        userPassword: document.getElementById("password").value
    };

    try {
        const response = await fetch("http://localhost:8080/user", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        if (response.status === 201) {
            message.textContent = "Signup successful! Redirecting...";
            setTimeout(() => {
                window.location.href = "login.html";
            }, 1500);
        } else if (response.status === 404) {
            message.textContent = "User not saved!";
        } else if (response.status === 400) {
            message.textContent = "Invalid data!";
        } else {
            message.textContent = "Signup failed!";
        }

    } catch (err) {
        console.error(err);
        message.textContent = "Server error!";
    }
});
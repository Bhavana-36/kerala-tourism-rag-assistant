window.onload = async function () {

    const user = JSON.parse(localStorage.getItem("user"));
    const token = localStorage.getItem("token");

    // ❌ not logged in
    if (!user || !token) {
        window.location.href = "login.html";
        return;
    }

    // ❌ not admin
    if (user.role !== "ADMIN") {
        alert("Access denied!");
        window.location.href = "home.html";
        return;
    }

    // ✅ welcome message
    document.getElementById("welcome").textContent =
        "Welcome " + user.userName;

    try {
        const response = await fetch("http://localhost:8080/users", {
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const users = await response.json();

        displayUsers(users);

    } catch (err) {
        console.error(err);
    }
};

// display users
function displayUsers(users) {
    const tbody = document.querySelector("#userTable tbody");

    users.forEach(user => {
        const row = `<tr>
            <td>${user.userId}</td>
            <td>${user.userName}</td>
            <td>${user.userEmail}</td>
        </tr>`;

        tbody.innerHTML += row;
    });
}

// logout
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}
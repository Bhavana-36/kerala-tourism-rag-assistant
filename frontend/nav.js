window.onload = function () {

    const user = JSON.parse(localStorage.getItem("user"));
    const userNameSpan = document.getElementById("userName");
    const userIcon = document.getElementById("userIcon");

    // ✅ If user logged in
    if (user) {
        userNameSpan.textContent = user.userName;

        userIcon.onclick = () => {
            if (confirm("Logout?")) {
                localStorage.clear();
                window.location.href = "login.html";
            }
        };

    } else {
        userNameSpan.textContent = "";

        userIcon.onclick = () => {
            window.location.href = "login.html";
        };
    }
};
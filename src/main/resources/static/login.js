document.getElementById("loginForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const message = document.getElementById("loginMessage");
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    message.textContent = "Logowanie…";
    message.className = "message";

    try {
        const res = await fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });
        const data = await res.json();

        if (!res.ok) {
            message.textContent = data.message || "Błąd logowania.";
            message.className = "message error";
            return;
        }

        window.location.href = data.mustChangePassword ? "/change-password.html" : "/arduino.html";
    } catch {
        message.textContent = "Brak połączenia z serwerem.";
        message.className = "message error";
    }
});
document.getElementById("loginForm").addEventListener("submit", (event) => {
    event.preventDefault();
    const message = document.getElementById("loginMessage");
    message.textContent = "Logowanie nie jest jeszcze dostępne — dodaj implementację serwisu uwierzytelniania.";
    message.className = "message error";
});

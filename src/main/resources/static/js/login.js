if (sessionStorage.getItem("token")) location.replace("index.html");

document.getElementById("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const err = document.getElementById("loginError");
  const btn = document.getElementById("loginBtn");
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  err.classList.add("d-none");
  if (!email || !password) {
    err.textContent = "Please enter your email and password.";
    err.classList.remove("d-none");
    return;
  }
  btn.disabled = true;
  try {
    const res = await fetch("/api/v1/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password })
    });
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new Error((data && data.message) || "Login failed");
    sessionStorage.setItem("token", data.token);
    sessionStorage.setItem("email", data.email);
    location.replace("index.html");
  } catch (ex) {
    err.textContent = ex.message;
    err.classList.remove("d-none");
  } finally {
    btn.disabled = false;
  }
});

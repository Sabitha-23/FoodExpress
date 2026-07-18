// Base URL of the Spring Boot backend
const API_BASE = "http://localhost:8080/api";

function getToken() {
    return localStorage.getItem("token");
}

function getUser() {
    const raw = localStorage.getItem("user");
    return raw ? JSON.parse(raw) : null;
}

function saveSession(authResponse) {
    localStorage.setItem("token", authResponse.token);
    localStorage.setItem("user", JSON.stringify({
        id: authResponse.userId,
        name: authResponse.name,
        email: authResponse.email,
        role: authResponse.role
    }));
}

function clearSession() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
}

function requireAuth(role) {
    const user = getUser();
    if (!user || !getToken()) {
        window.location.href = "login.html";
        return null;
    }
    if (role && user.role !== role) {
        alert("You don't have access to this page.");
        window.location.href = "index.html";
        return null;
    }
    return user;
}

async function apiRequest(path, method = "GET", body = null) {
    const headers = { "Content-Type": "application/json" };
    const token = getToken();
    if (token) headers["Authorization"] = "Bearer " + token;

    const response = await fetch(API_BASE + path, {
        method,
        headers,
        body: body ? JSON.stringify(body) : null
    });

    let data = null;
    try {
        data = await response.json();
    } catch (e) {
        // no body
    }

    if (!response.ok) {
        const message = (data && data.message) ? data.message : "Request failed (" + response.status + ")";
        throw new Error(message);
    }

    return data;
}

function formatCurrency(amount) {
    return "₹" + Number(amount).toFixed(2);
}

function showError(elementId, message) {
    const el = document.getElementById(elementId);
    if (el) {
        el.textContent = message;
        el.classList.remove("d-none");
    }
}

// Updates the shared navbar based on login state. Call on every page.
function renderNavbar() {
    const user = getUser();
    const authArea = document.getElementById("navAuthArea");
    if (!authArea) return;

    if (user) {
        let dashboardLink = "";
        if (user.role === "RESTAURANT_OWNER") {
            dashboardLink = `<a class="nav-link d-inline" href="dashboard.html">My Restaurant</a>`;
        } else {
            dashboardLink = `<a class="nav-link d-inline" href="orders.html">My Orders</a>`;
        }
        authArea.innerHTML = `
            ${dashboardLink}
            <span class="navbar-text mx-2">Hi, ${user.name}</span>
            <button class="btn btn-outline-secondary btn-sm" onclick="logout()">Logout</button>
        `;
    } else {
        authArea.innerHTML = `
            <a class="btn btn-outline-secondary btn-sm me-2" href="login.html">Login</a>
            <a class="btn btn-brand btn-sm" href="register.html">Sign Up</a>
        `;
    }
}

function logout() {
    clearSession();
    window.location.href = "index.html";
}

document.addEventListener("DOMContentLoaded", renderNavbar);

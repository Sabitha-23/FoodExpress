requireAuth("RESTAURANT_OWNER");

let myRestaurant = null;

async function init() {
    try {
        const restaurants = await apiRequest("/restaurants/my");

        if (restaurants.length === 0) {
            document.getElementById("noRestaurantSection").classList.remove("d-none");
        } else {
            myRestaurant = restaurants[0];
            document.getElementById("dashboardSection").classList.remove("d-none");
            populateSettingsForm();
            loadMenuItems();
        }
    } catch (err) {
        showError("errorBox", err.message);
    }
}

// ---------- Restaurant creation ----------
document.getElementById("createRestaurantForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        myRestaurant = await apiRequest("/restaurants", "POST", {
            name: document.getElementById("rName").value.trim(),
            cuisineType: document.getElementById("rCuisine").value.trim(),
            description: document.getElementById("rDescription").value.trim(),
            address: document.getElementById("rAddress").value.trim(),
            imageUrl: document.getElementById("rImage").value.trim()
        });
        document.getElementById("noRestaurantSection").classList.add("d-none");
        document.getElementById("dashboardSection").classList.remove("d-none");
        populateSettingsForm();
        loadMenuItems();
    } catch (err) {
        showError("createErrorBox", err.message);
    }
});

// ---------- Tabs ----------
function switchTab(btn) {
    document.querySelectorAll(".nav-tabs .nav-link").forEach(b => b.classList.remove("active"));
    document.querySelectorAll(".tab-pane").forEach(p => p.classList.add("d-none"));

    btn.classList.add("active");
    const tabId = btn.getAttribute("data-tab");
    document.getElementById(tabId).classList.remove("d-none");

    if (tabId === "ordersTab") loadOrders();
    if (tabId === "feedbackTab") loadFeedback();
}

// ---------- Menu management ----------
async function loadMenuItems() {
    try {
        const items = await apiRequest(`/restaurants/${myRestaurant.id}/menu`);
        const listEl = document.getElementById("menuItemsList");

        if (items.length === 0) {
            listEl.innerHTML = `<p class="text-muted">No menu items yet. Add your first dish!</p>`;
            return;
        }

        listEl.innerHTML = items.map(item => `
            <div class="col-md-4">
              <div class="card menu-card h-100 p-3">
                <h6>${item.name}</h6>
                <p class="small text-muted">${item.description || ""}</p>
                <div class="d-flex justify-content-between">
                  <strong>${formatCurrency(item.price)}</strong>
                  <span class="badge ${item.available ? 'bg-success' : 'bg-secondary'}">${item.available ? 'Available' : 'Unavailable'}</span>
                </div>
                <div class="mt-2 d-flex gap-2">
                  <button class="btn btn-sm btn-outline-secondary" onclick='editMenuItem(${JSON.stringify(item)})'>Edit</button>
                  <button class="btn btn-sm btn-outline-danger" onclick="deleteMenuItem(${item.id})">Remove</button>
                </div>
              </div>
            </div>
        `).join("");
    } catch (err) {
        showError("errorBox", err.message);
    }
}

function openMenuItemForm() {
    document.getElementById("menuModalTitle").textContent = "Add Menu Item";
    document.getElementById("menuItemId").value = "";
    document.getElementById("miName").value = "";
    document.getElementById("miDescription").value = "";
    document.getElementById("miPrice").value = "";
    document.getElementById("miCategory").value = "";
    document.getElementById("miImage").value = "";
    document.getElementById("miAvailable").checked = true;
    new bootstrap.Modal(document.getElementById("menuItemModal")).show();
}

function editMenuItem(item) {
    document.getElementById("menuModalTitle").textContent = "Edit Menu Item";
    document.getElementById("menuItemId").value = item.id;
    document.getElementById("miName").value = item.name;
    document.getElementById("miDescription").value = item.description || "";
    document.getElementById("miPrice").value = item.price;
    document.getElementById("miCategory").value = item.category || "";
    document.getElementById("miImage").value = item.imageUrl || "";
    document.getElementById("miAvailable").checked = item.available;
    new bootstrap.Modal(document.getElementById("menuItemModal")).show();
}

async function saveMenuItem() {
    const id = document.getElementById("menuItemId").value;
    const payload = {
        name: document.getElementById("miName").value.trim(),
        description: document.getElementById("miDescription").value.trim(),
        price: Number(document.getElementById("miPrice").value),
        category: document.getElementById("miCategory").value.trim(),
        imageUrl: document.getElementById("miImage").value.trim(),
        available: document.getElementById("miAvailable").checked
    };

    try {
        if (id) {
            await apiRequest(`/menu/${id}`, "PUT", payload);
        } else {
            await apiRequest(`/restaurants/${myRestaurant.id}/menu`, "POST", payload);
        }
        bootstrap.Modal.getInstance(document.getElementById("menuItemModal")).hide();
        loadMenuItems();
    } catch (err) {
        alert(err.message);
    }
}

async function deleteMenuItem(id) {
    if (!confirm("Remove this item from your menu?")) return;
    try {
        await apiRequest(`/menu/${id}`, "DELETE");
        loadMenuItems();
    } catch (err) {
        alert(err.message);
    }
}

// ---------- Orders management ----------
async function loadOrders() {
    try {
        const orders = await apiRequest(`/orders/restaurant/${myRestaurant.id}`);
        const listEl = document.getElementById("restaurantOrdersList");

        if (orders.length === 0) {
            listEl.innerHTML = `<p class="text-muted">No orders yet.</p>`;
            return;
        }

        const statusOptions = ["PLACED", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"];

        listEl.innerHTML = orders.map(order => `
            <div class="card mb-3 p-3">
              <div class="d-flex justify-content-between align-items-start">
                <div>
                  <h6>Order #${order.id} — ${order.customer.name}</h6>
                  <small class="text-muted">${new Date(order.orderDate).toLocaleString()}</small><br>
                  <small class="text-muted">Deliver to: ${order.deliveryAddress || "N/A"}</small>
                </div>
                <span class="badge badge-status status-${order.status}">${order.status.replaceAll("_", " ")}</span>
              </div>
              <hr>
              ${order.orderItems.map(oi => `
                <div class="d-flex justify-content-between small">
                  <span>${oi.menuItem.name} x ${oi.quantity}</span>
                  <span>${formatCurrency(oi.price * oi.quantity)}</span>
                </div>
              `).join("")}
              <hr>
              <div class="d-flex justify-content-between fw-bold mb-2">
                <span>Total</span>
                <span>${formatCurrency(order.totalAmount)}</span>
              </div>
              <div class="d-flex gap-2 align-items-center">
                <label class="small mb-0">Update status:</label>
                <select class="form-select form-select-sm w-auto" onchange="updateOrderStatus(${order.id}, this.value)">
                  ${statusOptions.map(s => `<option value="${s}" ${s === order.status ? "selected" : ""}>${s.replaceAll("_"," ")}</option>`).join("")}
                </select>
              </div>
            </div>
        `).join("");
    } catch (err) {
        showError("errorBox", err.message);
    }
}

async function updateOrderStatus(orderId, status) {
    try {
        await apiRequest(`/orders/${orderId}/status`, "PUT", { status });
        loadOrders();
    } catch (err) {
        alert(err.message);
    }
}

// ---------- Feedback ----------
async function loadFeedback() {
    try {
        const feedback = await apiRequest(`/feedback/restaurant/${myRestaurant.id}`);
        const listEl = document.getElementById("restaurantFeedbackList");

        if (feedback.length === 0) {
            listEl.innerHTML = `<p class="text-muted">No feedback received yet.</p>`;
            return;
        }

        listEl.innerHTML = feedback.map(f => `
            <div class="card mb-2 p-3">
              <strong>${"★".repeat(f.rating)}${"☆".repeat(5 - f.rating)}</strong> — ${f.customer.name}
              <p class="mb-0 mt-1">${f.comment || ""}</p>
              <small class="text-muted">${new Date(f.createdDate).toLocaleDateString()}</small>
            </div>
        `).join("");
    } catch (err) {
        showError("errorBox", err.message);
    }
}

// ---------- Settings ----------
function populateSettingsForm() {
    document.getElementById("eName").value = myRestaurant.name;
    document.getElementById("eCuisine").value = myRestaurant.cuisineType || "";
    document.getElementById("eDescription").value = myRestaurant.description || "";
    document.getElementById("eAddress").value = myRestaurant.address || "";
    document.getElementById("eImage").value = myRestaurant.imageUrl || "";
}

document.getElementById("editRestaurantForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        myRestaurant = await apiRequest(`/restaurants/${myRestaurant.id}`, "PUT", {
            name: document.getElementById("eName").value.trim(),
            cuisineType: document.getElementById("eCuisine").value.trim(),
            description: document.getElementById("eDescription").value.trim(),
            address: document.getElementById("eAddress").value.trim(),
            imageUrl: document.getElementById("eImage").value.trim()
        });
        alert("Restaurant details updated.");
    } catch (err) {
        alert(err.message);
    }
});

init();

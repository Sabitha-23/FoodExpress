// Cart is stored in localStorage, scoped to a single restaurant at a time.
// Structure: { restaurantId, restaurantName, items: [{ menuItemId, name, price, quantity }] }

function getCart() {
    const raw = localStorage.getItem("cart");
    return raw ? JSON.parse(raw) : null;
}

function saveCart(cart) {
    localStorage.setItem("cart", JSON.stringify(cart));
}

function clearCart() {
    localStorage.removeItem("cart");
}

function addToCart(restaurantId, restaurantName, menuItem) {
    let cart = getCart();

    // If switching restaurants, confirm and reset the cart
    if (cart && cart.restaurantId !== restaurantId) {
        const proceed = confirm("Your cart has items from another restaurant. Start a new cart for this restaurant?");
        if (!proceed) return;
        cart = null;
    }

    if (!cart) {
        cart = { restaurantId, restaurantName, items: [] };
    }

    const existing = cart.items.find(i => i.menuItemId === menuItem.id);
    if (existing) {
        existing.quantity += 1;
    } else {
        cart.items.push({
            menuItemId: menuItem.id,
            name: menuItem.name,
            price: menuItem.price,
            quantity: 1
        });
    }

    saveCart(cart);
    updateCartBadge();
}

function updateItemQuantity(menuItemId, delta) {
    const cart = getCart();
    if (!cart) return;

    const item = cart.items.find(i => i.menuItemId === menuItemId);
    if (!item) return;

    item.quantity += delta;
    if (item.quantity <= 0) {
        cart.items = cart.items.filter(i => i.menuItemId !== menuItemId);
    }

    if (cart.items.length === 0) {
        clearCart();
    } else {
        saveCart(cart);
    }
    updateCartBadge();
}

function cartTotal() {
    const cart = getCart();
    if (!cart) return 0;
    return cart.items.reduce((sum, i) => sum + i.price * i.quantity, 0);
}

function cartItemCount() {
    const cart = getCart();
    if (!cart) return 0;
    return cart.items.reduce((sum, i) => sum + i.quantity, 0);
}

function updateCartBadge() {
    const badge = document.getElementById("cartBadge");
    if (badge) {
        const count = cartItemCount();
        badge.textContent = count;
        badge.classList.toggle("d-none", count === 0);
    }
}

document.addEventListener("DOMContentLoaded", updateCartBadge);

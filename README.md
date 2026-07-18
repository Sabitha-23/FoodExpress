# Online Food Ordering System

A full-stack food ordering platform. Customers browse restaurants, order food, pay online, and track deliveries. Restaurant owners manage their menu, incoming orders, and customer feedback.

**Stack**
- Backend: Java 17, Spring Boot 3.2 (Spring Web, Spring Data JPA, Spring Security + JWT)
- Database: MySQL
- Frontend: HTML, CSS, Bootstrap 5, vanilla JavaScript (fetch API)

---

## 1. Project Structure

```
online-food-ordering-system/
├── backend/                     Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/foodapp/
│       ├── model/                Entities (User, Restaurant, MenuItem, Order, OrderItem, Payment, Feedback)
│       ├── repository/           Spring Data JPA repositories
│       ├── service/               Business logic
│       ├── controller/           REST endpoints
│       ├── security/              JWT auth (filter, util, user details)
│       ├── config/                Security + CORS config
│       ├── dto/                   Request/response objects
│       └── exception/             Global error handling
└── frontend/                    Static HTML/CSS/JS client
    ├── index.html                Browse restaurants
    ├── login.html / register.html
    ├── restaurant.html            Menu + reviews for one restaurant
    ├── cart.html / checkout.html
    ├── orders.html                Customer order tracking
    ├── dashboard.html             Restaurant owner panel
    ├── css/style.css
    └── js/ (api.js, auth.js, cart.js, dashboard.js)
```

## 2. Backend Setup

**Prerequisites:** JDK 17+, Maven, MySQL 8 running locally.

1. Create the database (or let the app do it automatically):
   ```sql
   CREATE DATABASE food_ordering_db;
   ```
2. Open `backend/src/main/resources/application.properties` and set your MySQL username/password:
   ```
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   Also change `app.jwt.secret` to your own long random string before deploying anywhere real.
3. Run the app:
   ```
   cd backend
   mvn spring-boot:run
   ```
   Spring Boot will auto-create all tables on first run (`spring.jpa.hibernate.ddl-auto=update`). The API runs at `http://localhost:8080`.

## 3. Frontend Setup

The frontend is plain static files — no build step needed.

1. Open `frontend/js/api.js` and confirm `API_BASE` points at your backend (`http://localhost:8080/api` by default).
2. Serve the folder with any static server, e.g. VS Code's **Live Server** extension, or:
   ```
   cd frontend
   python -m http.server 5500
   ```
3. Visit `http://localhost:5500/index.html`.
4. If you change the frontend port, add it to `app.cors.allowed-origins` in `application.properties`.

## 4. How the System Works

**Roles:** `CUSTOMER` and `RESTAURANT_OWNER` (both self-register through `/register.html`).

**Customer flow:** browse restaurants → view menu → add items to cart (stored in `localStorage`) → checkout → order is placed, then a simulated payment is charged → track order status live on `orders.html` → leave feedback once delivered.

**Restaurant owner flow:** register/login → create restaurant profile (one per owner in this version) → add/edit/remove menu items → view incoming orders and move them through statuses (`PLACED → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED`, or `CANCELLED`) → view customer feedback and ratings.

**Security:** Passwords are BCrypt-hashed. Login returns a JWT, stored in `localStorage` and sent as `Authorization: Bearer <token>` on every subsequent request. Endpoints are role-protected with `@PreAuthorize`.

**Payments:** `PaymentService` simulates a successful transaction and generates a mock transaction ID — there's no real payment gateway wired in. To go live, swap this out for a real integration (Razorpay, Stripe, etc.) and verify the signed webhook instead of trusting the client.

## 5. Key API Endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create account (CUSTOMER or RESTAURANT_OWNER) |
| POST | `/api/auth/login` | Public | Get JWT |
| GET | `/api/restaurants?search=` | Public | Browse/search restaurants |
| GET | `/api/restaurants/{id}` | Public | Restaurant detail |
| POST/PUT/DELETE | `/api/restaurants` | Owner | Manage own restaurant |
| GET | `/api/restaurants/{id}/menu` | Public | View menu |
| POST/PUT/DELETE | `/api/menu/...` | Owner | Manage menu items |
| POST | `/api/orders` | Customer | Place an order |
| GET | `/api/orders/my` | Customer | Order history/tracking |
| GET | `/api/orders/restaurant/{id}` | Owner | Incoming orders |
| PUT | `/api/orders/{id}/status` | Owner | Update order status |
| POST | `/api/payments/{orderId}` | Customer | Simulate payment |
| POST | `/api/feedback` | Customer | Rate a restaurant/order |
| GET | `/api/feedback/restaurant/{id}` | Public | View reviews |

## 6. Notes & Possible Extensions

- Currently one restaurant per owner account — extend `Restaurant` ownership logic if you need multiple.
- No image upload; menu/restaurant images are just URLs.
- Order tracking on the customer page polls every 15 seconds; a production version would use WebSockets/SSE for real-time push updates.
- Add an admin role/panel if you need platform-wide oversight (user management, disputes, etc.).

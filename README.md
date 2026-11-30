# ShelfLife: Online Book Store

A web application where customers browse and search books, add them to a cart, place orders and track them, and where admins manage the catalogue, orders and users.

**Tech stack:** Java 17 · Spring Boot 3.4 · Spring MVC · Spring Data JPA · Spring Security · MySQL · Thymeleaf

---

## Features

| Area | What you can do |
|---|---|
| **User registration & login** | Create an account, log in and out. Passwords are stored as BCrypt hashes. |
| **Browse & search books** | Paginated catalogue, search by title or author, filter by category, book detail page with stock status. |
| **Cart & checkout** | Add books, change quantities, remove items, enter a delivery address, then pay by **cash on delivery** or **online** (UPI, card or net banking via a built-in test payment page). |
| **Payments** | Choose *Cash on delivery* or *Pay online* at checkout. Online orders can be paid straight away or later from *My orders* (*Pay now*). Cash orders are marked paid when the admin marks them *Delivered*. Online orders can't be shipped until paid, and cancelling a paid order flags a refund. |
| **Order management** | Customers see their order history and can cancel while an order is still *Placed*. Admins move orders through *Placed → Shipped → Delivered* or cancel them. Cancelling puts copies back in stock. |
| **Admin dashboard** | Revenue, order, book and user counts; low-stock list; recent orders. Add, edit and delete books; enable or disable user accounts. |

Roles: `USER` (customers) and `ADMIN`. Everything under `/admin` requires `ADMIN`; cart, checkout and orders require login.

## Quick start

### Prerequisites
- JDK 17 or newer
- Maven 3.9+ (or use your IDE's Maven support)
- MySQL 8 (optional: see the H2 option below)
- If you open the project in an IDE, install the **Lombok** plugin and enable annotation processing

### Option A: run with MySQL

1. Make sure MySQL is running. The database `bookstore` is created automatically on first start.
2. Set your credentials (defaults are `root` / `root`):

   ```bash
   # Linux / macOS
   export DB_USERNAME=root
   export DB_PASSWORD=your_password

   # Windows PowerShell
   $env:DB_USERNAME="root"; $env:DB_PASSWORD="your_password"
   ```

3. Start the app:

   ```bash
   mvn spring-boot:run
   ```

4. Open <http://localhost:8080>

### Option B: run without MySQL (in-memory H2)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Data is kept in memory and re-seeded on each start. Good for a quick look.

## Sign-in accounts (created on first start)

| Role | Email | Password |
|---|---|---|
| Admin | `admin@shelflife.com` | `Admin@123` |
| Customer | `user@shelflife.com` | `User@1234` |

Change these before deploying anywhere public. Set `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables before the **first** start, or change the password in the database afterwards. The app also seeds 5 categories and 12 sample books.

## Configuration

All settings live in `src/main/resources/application.properties`.

| Setting | Environment variable | Default |
|---|---|---|
| Database URL | `DB_URL` | `jdbc:mysql://localhost:3306/bookstore?createDatabaseIfNotExist=true...` |
| Database user | `DB_USERNAME` | `root` |
| Database password | `DB_PASSWORD` | `root` |
| Seed admin email | `ADMIN_EMAIL` | `admin@shelflife.com` |
| Seed admin password | `ADMIN_PASSWORD` | `Admin@123` |

## Project structure

```
bookstore/
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/example/bookstore
    │   │   ├── BookStoreApplication.java
    │   │   ├── config/        SecurityConfig, DataInitializer (seed data), MoneyFormatter
    │   │   ├── model/         User, Role, Category, Book, CartItem, Order, OrderItem, OrderStatus
    │   │   ├── repository/    Spring Data JPA repositories
    │   │   ├── service/       Business logic: BookService, CartService, OrderService, UserService
    │   │   ├── dto/           Form objects with validation: RegisterForm, BookForm, CheckoutForm
    │   │   └── web/           Controllers: Home, Auth, Cart, Order, Admin (+ GlobalModelAttributes)
    │   └── resources
    │       ├── application.properties
    │       ├── application-h2.properties
    │       ├── static/css/style.css
    │       └── templates/     Thymeleaf pages
    │           ├── fragments/layout.html   header, footer, flash messages, book cover, admin tabs
    │           ├── index.html, book-detail.html, login.html, register.html
    │           ├── cart.html, checkout.html, orders.html, order-detail.html, error.html
    │           └── admin/     dashboard.html, books.html, book-form.html, orders.html, users.html
    └── test/                  Integration tests (H2, no MySQL needed)
```

## Pages and routes

| URL | Access | Purpose |
|---|---|---|
| `GET /` | Public | Home, catalogue, search (`?q=`), category filter (`?category=`), pages (`?page=`) |
| `GET /books/{id}` | Public | Book detail |
| `GET /login`, `GET/POST /register` | Public | Authentication |
| `GET /cart`, `POST /cart/add`, `/cart/update`, `/cart/remove` | Logged in | Cart |
| `GET/POST /checkout` | Logged in | Place an order (choose payment method) |
| `GET /payment/{id}`, `POST /payment/{id}/pay`, `/payment/{id}/fail` | Logged in | Test online payment |
| `GET /orders`, `GET /orders/{id}`, `POST /orders/{id}/cancel` | Logged in | Order history |
| `GET /admin` | Admin | Dashboard |
| `/admin/books`, `/admin/books/new`, `/admin/books/{id}/edit` | Admin | Manage catalogue |
| `/admin/orders`, `POST /admin/orders/{id}/status` | Admin | Manage orders |
| `/admin/users`, `POST /admin/users/{id}/toggle` | Admin | Enable or disable accounts |

## Database model

```
users ──< cart_item >── book >── category
  │                      │
  └──< orders ──< order_item ──┘
```

- `order_item` stores a snapshot of the title and unit price, so old orders stay correct if a book changes later.
- `book` has a `@Version` column (optimistic locking) so two customers can't both buy the last copy.
- `cart_item` has a unique `(user_id, book_id)` constraint, so adding the same book twice increases the quantity.

## Payments

- **Cash on delivery:** the order is placed immediately with payment *Pay on delivery*.
- **Pay online:** the order is created, then the customer lands on `/payment/{orderId}`. If they leave without paying, the order stays *Awaiting payment* and they can finish from *My orders*, or cancel it (stock goes back on the shelf).
- **This is a test payment page.** `PaymentController` marks the order as paid without charging anyone, so **don't take real orders with it**. To go live, integrate a gateway such as Razorpay: create the gateway order on the server, open its checkout, and confirm the payment by verifying the gateway's signature or webhook before calling `OrderService.markPaid`.
- Order columns added: `payment_method`, `payment_status`, `payment_reference`, `paid_at`. Existing databases are upgraded automatically on start, and old orders default to cash on delivery.

## Design notes

- **Layered architecture:** controllers handle HTTP, services hold the rules (stock checks, cancel and restock), repositories talk to the database.
- **Security:** form login with Spring Security, CSRF protection on every POST, BCrypt hashing, role-based URL rules, and ownership checks so a customer can only open their own orders.
- **Validation:** Bean Validation on all forms with inline error messages.
- **Book covers** are drawn with CSS from each book's colour, so the app needs no image uploads or external image hosting. The pages load two Google Fonts and fall back to system fonts if offline.

## Run the tests

```bash
mvn test
```

Tests start the app against in-memory H2 and check page rendering, access rules (anonymous, customer, admin), and the order flow (stock reduced on checkout, restored on cancel, no checkout of an empty cart).

## Build a runnable JAR

```bash
mvn clean package
java -jar target/bookstore-1.0.0.jar
```

## Troubleshooting

- **`Access denied for user 'root'`:** set `DB_USERNAME` and `DB_PASSWORD` to match your MySQL account.
- **Port 8080 already in use:** add `server.port=8081` to `application.properties`.
- **Red errors on `getX()` / `setX()` in the IDE:** install the Lombok plugin and turn on annotation processing.
- **Seed data didn't appear:** seeding runs only when the tables are empty. Drop the `bookstore` database to start fresh.

## Ideas for next steps

- Replace the built-in test payment page with a real gateway (Razorpay or Stripe) and verify payments on the server
- Book reviews, ratings and a wishlist
- Filters for price range and author; category management in the admin area
- Email confirmation for new orders
- REST API with Swagger/OpenAPI documentation
- Cover image uploads
- Dockerfile and docker-compose with MySQL, then deploy to AWS, Render or Railway

# ShopSphere – E-Commerce Backend

A secure and scalable e-commerce REST API built using Java, Spring Boot, Spring Security, JWT, Hibernate, and MySQL.

ShopSphere provides backend functionality for a multi-role e-commerce platform, including user authentication, product and category management, shopping cart, order processing, payment simulation, customer reviews, and administrative operations.

## 🚀 Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Maven | Dependency management |
| Lombok | Boilerplate reduction |
| Swagger / OpenAPI | API documentation |
| Postman | API testing |

## ✨ Key Features

### Authentication & Authorization
- User registration and login.
- JWT-based stateless authentication.
- BCrypt password hashing.
- Role-Based Access Control (RBAC).
- Protected REST API endpoints.

### User Roles
- **ADMIN** – Administrative operations and dashboard statistics.
- **SELLER** – Seller-related product and order management.
- **CUSTOMER** – Shopping, cart, orders, and reviews.

### Product & Category Management
- Product CRUD operations.
- Category management.
- Product stock management.
- Product availability checks.

### Shopping Cart & Wishlist
- Add products to cart.
- Update product quantities.
- Remove cart items.
- Retrieve cart details.
- Add, retrieve, and remove wishlist items.

### Order Management
- Checkout and order creation.
- Order history and order details.
- Shipping information snapshot.
- Stock validation during checkout.
- Pessimistic locking to help prevent concurrent stock updates.

### Payment Simulation
- Cash on Delivery (COD).
- Card payment simulation.
- UPI payment simulation.
- Payment status management.

### Product Reviews
- Reviews restricted to eligible customers who purchased the product.
- Rating validation.
- Duplicate review prevention.
- Update and delete reviews.

### Admin Dashboard
- Dashboard statistics.
- Customer management.
- Seller management.
- Product and category management.
- Order and payment management.
- Inventory management.
- Notifications management.

### Seller Management
- Seller application management.
- Seller profile management.
- Seller dashboard.
- Seller product management.
- Seller order management.

### Additional Features
- Address management.
- Coupon validation.
- Global exception handling.
- Request validation.
- Pagination and sorting.

## 🔐 Security Implementation

ShopSphere implements several security mechanisms:

- Spring Security for endpoint protection.
- JWT authentication for stateless API access.
- BCrypt for secure password hashing.
- Role-based authorization.
- Custom JWT authentication filter.
- Custom UserDetailsService implementation.
- Protected endpoints based on user roles.

## 🏗️ Project Architecture

The project follows a layered architecture:

```text
src/main/java/com/shopsphere/
│
├── config/          # Application configuration
├── controller/      # REST API controllers
├── dto/             # Data Transfer Objects
├── entity/          # JPA entities
├── exception/       # Custom exceptions
├── repository/      # Database operations
├── security/        # JWT and security configuration
└── service/         # Business logic
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- JDK 21
- MySQL
- Git
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

```bash
git clone https://github.com/ImranKhan-Java/ShopShere-E-Commerce-Backend-.git
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA or your preferred IDE.

### 3. Create a MySQL Database

Create the database in MySQL:

```sql
CREATE DATABASE shopsphere_db;
```

### 4. Configure Application Properties

Open:

`src/main/resources/application.properties`

Configure your local MySQL username, password, and JWT secret.

**Important:** Do not commit database credentials or JWT secrets to GitHub.

### 5. Run the Application

Using Maven Wrapper on Windows:

```bash
.\mvnw.cmd spring-boot:run
```

Or run the main Spring Boot application class from your IDE.

## 📖 API Documentation

After starting the application, access Swagger UI at:

```text
http://localhost:8080/swagger-ui/index.html
```

Use the JWT authorization feature to test secured endpoints after logging in.

## 🧪 API Testing with Postman

ShopSphere includes a Postman collection covering its API modules.

### Available API Modules

- Authentication and Authorization
- Product and Category Management
- Shopping Cart and Wishlist
- Order Processing
- Payment Management
- Product Reviews and Ratings
- Address Management
- Admin Dashboard and Management
- Seller Dashboard and Management
- Seller Applications
- Notifications
- Coupon Validation

### Import Collection

1. Open Postman.
2. Click **Import**.
3. Select `shopshere.postman_collection.json`.
4. Set the base URL to `http://localhost:8080`.
5. Register and log in to obtain a JWT.
6. Use the JWT Bearer token to access secured endpoints.
7. Replace placeholder IDs with actual IDs returned by the API.

## 🛠️ Development Highlights

This project demonstrates practical backend development concepts:

- REST API development.
- Layered architecture.
- Dependency Injection.
- Spring Security and JWT.
- Role-Based Access Control.
- JPA entity relationships.
- Database transaction management.
- Pessimistic locking.
- Global exception handling.
- Bean validation.
- API documentation with Swagger.

## 👨‍💻 Developer

**Mohammad Imran**

Java Developer

**Skills:** Java | Spring Boot | Spring Security | Hibernate | JPA | MySQL | REST APIs

**GitHub:** https://github.com/ImranKhan-Java
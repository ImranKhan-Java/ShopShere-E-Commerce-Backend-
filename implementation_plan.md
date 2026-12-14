# ShopSphere API Implementation Plan

Based on the Postman collection `shopshere.postman_collection.json`, this plan divides the implementation work across the existing project folders.

## Project Structure
The project is a Java Spring Boot application with the following key folders:
- `src/main/java/com/shopsphere/controller` - REST API controllers
- `src/main/java/com/shopsphere/service` - Business logic services
- `src/main/java/com/shopsphere/repository` - Data access repositories
- `src/main/java/com/shopsphere/entity` - Database entities
- `src/main/java/com/shopsphere/dto` - Data transfer objects
- `src/main/java/com/shopsphere/exception` - Custom exceptions
- `src/main/java/com/shopsphere/security` - Security configurations
- `src/main/java/com/shopsphere/config` - Application configuration

## Implementation Plan by Feature Module

### 1. Product Module (`/api/products`)
**Postman Collection:** Product item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Add Product | POST | **Controller:** `ProductController.java` <br> **Service:** `ProductService.java` <br> **Repository:** `ProductRepository.java` <br> **Entity:** `Product.java` <br> **DTO:** `ProductRequestDTO.java`, `ProductResponseDTO.java` |
| Get All Products | GET | **Controller:** Update `ProductController.java` <br> **Service:** Add method `getAllProducts()` |
| Get Product by ID | GET | **Controller:** Add `getProductById()` endpoint <br> **Service:** Add `getProductById()` method |
| Update Product | PUT | **Controller:** Add `updateProduct()` endpoint <br> **Service:** Add `updateProduct()` method <br> **DTO:** Update DTOs |
| Delete Product | DELETE | **Controller:** Add `deleteProduct()` endpoint <br> **Service:** Add `deleteProduct()` method |

### 2. Category Module (`/api/categories`)
**Postman Collection:** Category item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Add Category | POST | **Controller:** `CategoryController.java` <br> **Service:** `CategoryService.java` <br> **Entity:** `Category.java` <br> **Repository:** `CategoryRepository.java` <br> **DTO:** `CategoryRequestDTO.java`, `CategoryResponseDTO.java` |
| Get All Categories | GET | **Controller:** Update `CategoryController.java` <br> **Service:** Add method |
| Get Category by ID | GET | **Controller:** Add `getCategoryById()` endpoint <br> **Service:** Add method |
| Update Category | PUT | **Controller:** Add `updateCategory()` endpoint <br> **Service:** Add method |
| Delete Category | DELETE | **Controller:** Add `deleteCategory()` endpoint <br> **Service:** Add method |

### 3. Order Module (`/api/orders`)
**Postman Collection:** Order item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Checkout | POST | **Controller:** `OrderController.java` <br> **Service:** `OrderService.java` <br> **Repository:** `OrderRepository.java` <br> **Entity:** `Order.java` <br> **DTO:** `OrderRequestDTO.java`, `OrderResponseDTO.java` <br> **Entity:** `OrderItem.java` |
| Get Order History | GET | **Controller:** Update `OrderController.java` <br> **Service:** Add method |
| Get Order by ID | GET | **Controller:** Add `getOrderById()` endpoint <br> **Service:** Add method |

### 4. Payment Module (`/api/payments`)
**Postman Collection:** Payment item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Initiate Payment | POST | **Controller:** `PaymentController.java` <br> **Service:** `PaymentService.java` <br> **DTO:** `PaymentRequestDTO.java`, `PaymentResponseDTO.java` |
| Get Payment by Order ID | GET | **Controller:** Add `getPaymentByOrderId()` endpoint <br> **Service:** Add method |

### 5. Cart Module (`/api/cart`)
**Postman Collection:** Cart item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Add to Cart | POST | **Controller:** `CartController.java` <br> **Service:** `CartService.java` <br> **DTO:** `CartItemRequestDTO.java`, `CartItemResponseDTO.java` |
| View Cart | GET | **Controller:** Update `CartController.java` <br> **Service:** Add method |
| Update Quantity | PUT | **Controller:** Add `updateQuantity()` endpoint <br> **Service:** Add method |
| Remove from Cart | DELETE | **Controller:** Add `removeFromCart()` endpoint <br> **Service:** Add method |

### 6. Authentication Module (`/api/auth`)
**Postman Collection:** Auth item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Register | POST | **Controller:** `AuthController.java` <br> **Service:** `AuthService.java` <br> **Repository:** User repository extension <br> **Entity:** `User.java` (if not existing) <br> **DTO:** `RegisterRequestDTO.java`, `LoginRequestDTO.java` |
| Login | POST | **Controller:** Update `AuthController.java` <br> **Service:** Add login method |

### 7. Admin Module (`/api/admin`)
**Postman Collection:** Admin item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Get All Orders | GET | **Controller:** `AdminController.java` <br> **Service:** `AdminService.java` <br> **Repository:** Extend `OrderRepository` |
| Update Order Status | PATCH | **Controller:** Add `updateOrderStatus()` endpoint <br> **Service:** Add method |
| Mark COD Payment Collected | PATCH | **Controller:** Add admin payment endpoint <br> **Service:** Add method |

### 8. Address Module (`/api/addresses`)
**Postman Collection:** Address item group

| API | Method | Java Files to Create/Modify |
|-----|--------|----------------------------|
| Add Address | POST | **Controller:** `AddressController.java` <br> **Service:** `AddressService.java` <br> **Entity:** `Address.java` <br> **Repository:** `AddressRepository.java` <br> **DTO:** `AddressRequestDTO.java`, `AddressResponseDTO.java` |
| Get All Addresses | GET | **Controller:** Update `AddressController.java` <br> **Service:** Add method |
| Get Address by ID | GET | **Controller:** Add `getAddressById()` endpoint <br> **Service:** Add method |
| Update Address | PUT | **Controller:** Add `updateAddress()` endpoint <br> **Service:** Add method |
| Delete Address | DELETE | **Controller:** Add `deleteAddress()` endpoint <br> **Service:** Add method |
| Set Default Address | PATCH | **Controller:** Add `setDefaultAddress()` endpoint <br> **Service:** Add method |

## Implementation Roadmap

### Phase 1: Foundation (Existing Structure)
- [ ] Review existing `controller`, `service`, `repository`, `entity`, `dto` folders
- [ ] Set up database schema for entities: Product, Category, Order, Payment, Cart, User, Address
- [ ] Configure Spring Data JPA repositories

### Phase 2: Core Modules
**Week 1-2:** Product & Category CRUD (most APIs)
- Create entities, DTOs, repositories, services, controllers
- Implement full CRUD operations

**Week 3-4:** Order & Payment
- Implement order checkout flow
- Integrate payment gateway basics
- Order status management

### Phase 3: Supporting Modules
- Cart management with session handling
- User authentication & registration
- Address management

### Phase 4: Admin & Utilities
- Admin panel APIs
- Payment collection status updates

## Folder-to-API Mapping Summary

```
src/main/java/com/shopsphere/controller/
   ├── ProductController.java       → /api/products/* (5 APIs)
   ├── CategoryController.java      → /api/categories/* (5 APIs)
   ├── OrderController.java         → /api/orders/* (3 APIs)
   ├── PaymentController.java       → /api/payments/* (2 APIs)
   ├── CartController.java          → /api/cart/* (4 APIs)
   ├── AuthController.java          → /api/auth/* (2 APIs)
   ├── AdminController.java         → /api/admin/* (3 APIs)
   └── AddressController.java       → /api/addresses/* (6 APIs)

src/main/java/com/shopsphere/service/
   ├── ProductService.java
   ├── CategoryService.java
   ├── OrderService.java
   ├── PaymentService.java
   ├── CartService.java
   ├── AuthService.java
   ├── AdminService.java
   └── AddressService.java

src/main/java/com/shopsphere/repository/
   ├── ProductRepository.java
   ├── CategoryRepository.java
   ├── OrderRepository.java
   ├── PaymentRepository.java (custom queries)
   ├── CartRepository.java
   ├── UserRepository.java (extends JpaRepository)
   └── AddressRepository.java

src/main/java/com/shopsphere/entity/
   ├── Product.java
   ├── Category.java
   ├── Order.java
   ├── OrderItem.java
   ├── Payment.java
   ├── Cart.java
   ├── User.java
   └── Address.java

src/main/java/com/shopsphere/dto/
   ├── ProductRequestDTO.java, ProductResponseDTO.java
   ├── CategoryRequestDTO.java, CategoryResponseDTO.java
   ├── OrderRequestDTO.java, OrderResponseDTO.java
   ├── PaymentRequestDTO.java, PaymentResponseDTO.java
   ├── CartItemRequestDTO.java, CartItemResponseDTO.java
   ├── RegisterRequestDTO.java, LoginRequestDTO.java
   ├── AddressRequestDTO.java, AddressResponseDTO.java
```

## API Endpoint Mapping (Base URL: http://localhost:8080)

| Category | Endpoint | Method |
|----------|----------|--------|
| Product | `/api/products` | GET, POST |
| Product | `/api/products/{productId}` | GET, PUT, DELETE |
| Category | `/api/categories` | GET, POST |
| Category | `/api/categories/{categoryId}` | GET, PUT, DELETE |
| Order | `/api/orders/checkout` | POST |
| Order | `/api/orders` | GET |
| Order | `/api/orders/{orderId}` | GET |
| Payment | `/api/payments` | POST |
| Payment | `/api/payments/orders/{orderId}` | GET |
| Cart | `/api/cart/items` | GET, POST |
| Cart | `/api/cart/items/{productId}` | PUT, DELETE |
| Auth | `/api/auth/register` | POST |
| Auth | `/api/auth/login` | POST |
| Admin | `/api/admin/orders` | GET |
| Admin | `/api/admin/orders/{orderId}/status` | PATCH |
| Admin | `/api/admin/payments/{paymentId}/collect` | PATCH |
| Address | `/api/addresses` | GET, POST |
| Address | `/api/addresses/{addressId}` | GET, PUT, DELETE |
| Address | `/api/addresses/{addressId}/default` | PATCH |
# 🛒 E-Commerce REST API

A production-ready e-commerce backend built with **Spring Boot 3.4.1** and **Java 21**.

## 🚀 Features

- **JWT Authentication** — Secure login with JSON Web Tokens
- **BCrypt Password Hashing** — Passwords never stored as plain text
- **Product & Category Management** — Full CRUD with filtering
- **Shopping Cart** — Add, update, remove items with real-time total calculation
- **Order Management** — Place orders from cart with price snapshot at order time
- **Input Validation** — Request validation with proper error messages
- **API Documentation** — Interactive Swagger UI

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Programming language |
| Spring Boot 3.4.1 | Application framework |
| Spring Security | Authentication & authorization |
| JWT (jjwt 0.12.6) | Stateless token-based auth |
| Spring Data JPA | Database ORM |
| MySQL | Relational database |
| Flyway | Database migrations |
| MapStruct | DTO mapping |
| Lombok | Boilerplate reduction |
| Swagger / OpenAPI | API documentation |

## 📐 Architecture

```
Controller → Service → Repository → Database
```

- **Controllers** — Handle HTTP requests and responses
- **Services** — Business logic (cart calculation, order processing)
- **Repositories** — Database access via Spring Data JPA
- **DTOs** — Clean separation between API layer and database layer
- **Entities** — JPA-mapped database tables

## 🗄️ Database Schema

```
users
 ├── profiles (one-to-one)
 ├── addresses (one-to-many)
 ├── carts → cart_items → products
 └── orders → order_items → products

categories → products
wishlist (users ↔ products many-to-many)
```

## 📋 API Endpoints

### Authentication
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/login` | Login, returns JWT token | ❌ |
| POST | `/users/create` | Register new user | ❌ |

### Products
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/products` | Get all products (filter by category) | ❌ |
| POST | `/products` | Create product | ✅ |
| PUT | `/products/{id}` | Update product | ✅ |
| DELETE | `/products/{id}` | Delete product | ✅ |

### Cart
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/cart` | Get current user's cart | ✅ |
| POST | `/cart/items` | Add item to cart | ✅ |
| PUT | `/cart/items/{id}` | Update item quantity | ✅ |
| DELETE | `/cart/items/{id}` | Remove item from cart | ✅ |
| DELETE | `/cart` | Clear entire cart | ✅ |

### Orders
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/orders` | Place order from cart | ✅ |
| GET | `/orders` | Get my orders | ✅ |
| GET | `/orders/{id}` | Get specific order | ✅ |

## ⚙️ Running Locally

### Prerequisites
- Java 21+
- MySQL 8+
- Maven

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git
cd YOUR_REPO_NAME
```

**2. Create `application-local.yaml`** in `src/main/resources/`:
```yaml
spring:
  datasource:
    username: your_mysql_username
    password: your_mysql_password

app:
  jwt:
    secret: "any-long-random-string-min-32-chars"
```

**3. Run the application**
```bash
./mvnw spring-boot:run
```

Flyway will automatically create the database and all tables.

**4. Open Swagger UI**
```
http://localhost:8080/swagger-ui.html
```

## 🔐 Authentication Flow

```
POST /auth/login  →  receive JWT token
Add header: Authorization: Bearer <token>
Access protected endpoints
```

## 👨‍💻 Author

**[Your Full Name]**
- GitHub: [@your_username](https://github.com/your_username)
- LinkedIn: [your-linkedin](https://linkedin.com/in/your-linkedin)
- Email: your@email.com
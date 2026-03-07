# Dynamic Pricing API 💰

A sophisticated Spring Boot backend service for an e-commerce platform that handles complex, real-time inventory tracking and dynamic pricing.

This service manages product variants, applies multiple dynamic pricing rules (e.g., Bulk, User-tier, BOGO), and ensures transactional data integrity under concurrent access (preventing overselling) using pessimistic locking.

---

## 🎯 Key Features

1. **Dynamic Pricing Engine:** Calculates prices based on a priority queue of active rules:
   * **Percentage / Fixed Amount Discounts**
   * **Bulk Discounts** (e.g., Buy 10+ get 15% off)
   * **User-Tier Pricing** (e.g., "VIP" user gets extra 5% off)
   * **BOGO (Buy One Get One)** 
   * **Promo Codes** (Applicable to orders based on conditions)
2. **Robust Inventory Management:**
   * Utilizes database **Pessimistic Locking** (`SELECT ... FOR UPDATE`) avoiding race conditions when users check out concurrently.
3. **Smart Cart & Reservations:**
   * Adds items to the cart and securely reserves inventory for a specific duration (15 minutes).
   * Snapshots the price dynamically calculated at the time of adding to prevent price fluctuations inside the cart.
4. **Automated Background Cleanup:**
   * A scheduled `@Scheduled` background job securely identifies expired cart `RESERVED` statuses and restores the stock quantity automatically.

---

## 🛠️ Tech Stack
* **Java 21**
* **Spring Boot 3.2.x** (Web, Data JPA, Validation)
* **PostgreSQL** (with pessimistic locking)
* **Maven** (dependency management)
* **Flyway** (database migrations, schema sync)
* **Spring Dotenv** (`.env` variable management)

---

## 🚀 Step-by-Step Setup Guide

### 1. Prerequisites
- **Java 21** installed (`java -version`)
- **Maven** installed (`mvn -version`)
- **PostgreSQL** installed and running on default port `5432`

### 2. Configure Database & Environment
The project relies on a `.env` file for configuration. The easiest way to run the database is via the included `docker-compose.yml`.

1. Create a `.env` file from the example:
   ```bash
   cp .env.example .env
   ```
2. Open `.env` and configure your database credentials to match the Docker settings:
   ```env
   SERVER_PORT=8080
   DB_HOST=localhost
   DB_PORT=5432
   DB_NAME=dynamic_pricing_db
   DB_USER=gpp_user
   DB_PASSWORD=gpp_password
   ```

### 3. Build the Application
Run Maven to download all dependencies and compile the code:
```bash
./mvnw clean install
```

### 4. Run the Application
The easiest way to run the entire stack (both the Spring Boot Application and the PostgreSQL database) is using Docker Compose:

```bash
docker compose up --build -d
```
*(The Spring Boot app will be available on `http://localhost:8080`)*

If you prefer running the application locally without Dockerizing the Java app:
```bash
# Start just the database
docker compose up postgres -d

# Run the Spring App natively
./mvnw spring-boot:run
```
*(Hibernate `ddl-auto=update` and Spring Data JPA will seamlessly structure the exact database tables on startup. No extra migration run required.)*

---

## 📖 API Documentation & Example Usage

The API revolves around Products, Pricing, and Cart Management. 

### 1️⃣ Products & Dynamic Calculations

**Create a Product with Variants**
```http
POST /api/products
Content-Type: application/json

{
  "name": "Wireless Headphones",
  "description": "Premium noise-canceling headphones",
  "basePrice": 200.00,
  "status": "ACTIVE",
  "variants": [
    {
      "sku": "WH-BLACK-01",
      "priceAdjustment": 0.00,
      "stockQuantity": 50
    },
    {
      "sku": "WH-RED-01",
      "priceAdjustment": 15.00,
      "stockQuantity": 20
    }
  ]
}
```

**Get All Products**
Returns a list of all products in the catalog.
```http
GET /api/products
```

**Get Product**
Returns a specific product, its categories, and its variants based on its ID.
```http
GET /api/products/{productId}
```

**Calculate Dynamic Price for Variant**
Returns the exact price after iterating through global pricing rules.
```http
GET /api/products/{variantId}/price?quantity=10&userTier=VIP&promoCode=WELCOME10
```
**Response Details:** Returns the `originalPrice`, `finalPrice`, and a `appliedDiscounts` array explaining exactly why the price changed.

---

## 2️⃣ Carts & Concurrent Inventory Rules

**Add Item to Cart (Creates 15-Min Reservation)**
```http
POST /api/cart/{userId}/items
Content-Type: application/json

{
  "variantId": "123e4567-e89b-12d3-a456-426614174000",
  "quantity": 2
}
```
*Behind the scenes: `InventoryService` locks the specific variant row. Subtracts from `stockQuantity` and adds to `reservedQuantity`. Locks `snapshottedPrice` in `CartItem`.*

**Retrieve User Cart**
```http
GET /api/cart/{userId}
```

**Checkout / Purchase Cart**
```http
POST /api/cart/{userId}/checkout
```
*Behind the scenes: Loops through the user's `RESERVED` items, permanently finalizes deductions, and removes reserved quantities.*

---

## 🧽 Automatic Background Cleanup
If a cart reservation surpasses 15 minutes, the `ReservationCleanupJob` runs a scheduled cleanup routine. It reverts the stock back into `available_quantity` and updates the `CartItemStatus` to `EXPIRED`. 

---

## 🧪 Running Tests
*(WIP)* Unit and integration tests can be executed via:
```bash
./mvnw test
```

## 📐 General Architecture Pattern 

* **Controllers Layer**: Isolates HTTP translation and mapping endpoints (e.g., `ProductController`, `CartController`).
* **Service Layer**: Handles core complex, multi-entity business logic and transactional scopes (`PricingService`, `InventoryService`).
* **Repository Layer**: Responsible for JPA interactions, specially engineered with `@Lock(LockModeType.PESSIMISTIC_WRITE)` to support atomic multi-threading.

# WebDev 2 - Lab 2: First Spring Boot Application

**Branch:** `week2`  
**Author:** Owen Copal

---

## 1. How to Build

To clean and package the application using the Maven Wrapper on Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

## 2. How to Run

To start the Spring Boot application locally:

```powershell
.\mvnw.cmd spring-boot:run
```

## 3. Port Used

- **Port:** `8082` (configured via `server.port=8082` in `src/main/resources/application.properties`)

## 4. Overview of Tasks 1–5

- **Task 1 — Spring Boot Project Setup & Custom Port (`Webdev2Application`, `application.properties`):** Bootstrapped the `com.copal.webdev2` Spring Boot application (`spring.application.name=webdev2`) and configured the embedded server port to `8082`.
- **Task 2 — Domain Model & In-Memory Repository (`Product`, `ProductRepository`):** Created the `Product` model with `name` and `price` (with non-negative price validation in `setPrice`) and the `@Repository` bean `ProductRepository` seeded with 6 products (`Laptop`, `Mouse`, `Keyboard`, `Monitor`, `Headset`, `Printer`) and a `findAll()` method.
- **Task 3 — Externalized Configuration (`ShopProperties`, `application.properties`):** Bound custom `shop.name=My Web Store` and `shop.currency=PHP` properties using `@Component` and `@ConfigurationProperties(prefix = "shop")` in `ShopProperties`.
- **Task 4 — Service Layer & Constructor Dependency Injection (`ProductService`):** Implemented `@Service` `ProductService` injecting `ProductRepository` and `ShopProperties` via constructor injection, exposing `getProductsAbovePrice(double threshold)`, `getAllProducts()`, `getShopName()`, and `getShopCurrency()`.
- **Task 5 — Startup Report Runner (`ReportRunner`):** Implemented `CommandLineRunner` in `@Component` `ReportRunner` to query products priced above `PHP 5000` through `ProductService` and print the formatted product report to the console on application startup.

## 5. Task 5 Startup Report Sample Output

```text
================================
       PRODUCT REPORT
================================
Shop: My Web Store
Currency: PHP

Products above PHP 5000:

Laptop - PHP 45000
Monitor - PHP 12000
Printer - PHP 8500
================================
```

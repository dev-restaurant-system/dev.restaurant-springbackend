# dev.restaurant-spring backend ⚙️

The centralized backend service powering the `dev.restaurant` ecosystem. Built with Spring Boot 3.3.x, this robust RESTful API handles all business logic, secure communications, state management, and data persistence for the Admin Web Dashboard, Customer Android App, and Delivery Partner App.

## 🛠 Tech Stack & Dependencies
* **Framework:** Spring Boot 3.3.2 (Java 17)
* **Data Access:** Spring Data JPA / Hibernate
* **Database:** MySQL 8.0+
* **Security:** Spring Security & `io.jsonwebtoken` (JWT)
* **Build Tool:** Maven
* **External APIs:** Razorpay SDK, MessageCentral API

---

## 🏛 System Architecture

Unlike the client-facing Android applications that utilize MVVM, this backend operates on a strict **N-Tier Layered Architecture** (MVC-based) to ensure separation of concerns, scalability, and maintainability.

* **Controller Layer (`@RestController`):** The entry point for all client traffic. Routes HTTP requests, handles basic payload validation, and manages HTTP response codes.
* **Service Layer (`@Service`):** The core engine of the application. Houses all complex business logic, including order state machine transitions, tax calculations, and external API orchestration.
* **Repository Layer (`@Repository`):** The data access abstraction. Utilizes Spring Data JPA interfaces to map directly to the MySQL database, completely abstracting away raw SQL queries via Hibernate.
* **Entity Layer (`@Entity`):** Plain Old Java Objects (POJOs) that act as the structural blueprints mapping directly to relational database tables.

###  Embedded Tomcat Server
This application utilizes Spring Boot's **Embedded Tomcat Server**. Unlike legacy Java enterprise applications that require manual `.war` file deployments to external server instances, this architecture packages the web server directly into the `.jar` executable. It runs autonomously and natively on port `8080`.

---

##  Core Integrations & Features

### 1. Stateless JWT Security
The system abandons traditional session cookies in favor of stateless JSON Web Tokens.
* **Authentication:** Users authenticate via database verification. Upon success, a Base64 encoded JWT is issued containing user claims and role definitions (`ADMIN`, `CUSTOMER`, `DELIVERY`).
* **Authorization:** A custom `JwtRequestFilter` intercepts all incoming requests, mathematically verifying the cryptographic signature of the Bearer token before granting access to secured endpoints.

### 2. OTP Authentication (MessageCentral)
Handles secure phone number verification and automated alerts.
* The system generates a cryptographic 6-digit OTP and binds it to a 5-minute expiration window.
* Leverages the **MessageCentral API** to dispatch real-time SMS messages to the user.
* Compares the user input against the active database session to authorize critical actions.

### 3. Razorpay Payment Gateway
Orchestrates secure financial transactions between the customer, the platform, and the banking network.
1. **Order Creation:** Backend securely calls Razorpay using private credentials to generate a unique `order_id`.
2. **Client Handoff:** The `order_id` is passed to the Android frontend to safely trigger the payment UI.
3. **Cryptographic Verification:** Upon successful payment, Razorpay sends a `signature` to the backend. The server mathematically verifies this signature using the `RAZORPAY_SECRET` to prevent spoofing before updating the order status to `PAID` in the database.

---

##  Local Development & Setup Instructions

### Prerequisites
* Java Development Kit (JDK) 17+
* MySQL Server 8.0+
* Maven 3.8+

### 1. Clone the Repository
```bash
git clone [https://github.com/dev-restaurant-system/dev.restaurant-springbackend.git](https://github.com/dev-restaurant-system/dev.restaurant-springbackend.git)
cd dev.restaurant-springbackend
```
### 2. Database Setup
Ensure your local MySQL instance is running on port 3306. Open your MySQL terminal and create the root database:
```aiexclude
CREATE DATABASE customerapp;
```
### 3. Environment Configuration
For security, credentials must not be hardcoded. Configure your local environment variables or update your local ```application.properties``` :
```aiexclude
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/customerapp?useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

# JWT Security
jwt.secret=YOUR_BASE64_ENCODED_SECRET_KEY

# MessageCentral
messagecentral.customerId=YOUR_CUSTOMER_ID
messagecentral.password=YOUR_PASSWORD_HASH

# Razorpay
razorpay.key.id=YOUR_KEY_ID
razorpay.key.secret=YOUR_KEY_SECRET
```
### 4. Build & Run Commands
To clean the project and compile a production-ready ```.jar ```:
```aiexclude
mvn clean install -DskipTests
```
To instantly boot the application for local API testing:
```aiexclude
mvn spring-boot:run
```
The API will initialize and become available at``` http://localhost:8080```
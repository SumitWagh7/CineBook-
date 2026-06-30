# CineBook Ticket Booking System With Ai
A complete production-ready full-stack AI-powered Movie Ticket Booking System featuring a Java Spring Boot backend, an Angular frontend, a MySQL database, and self-contained AI capability modules.

---

## Technical Stack

* **Backend:** Java 17 + Spring Boot 3.1.5 + Spring Security (JWT auth & BCrypt)
* **Frontend:** Angular 17 SPA + Bootstrap 5 + Bootstrap Icons
* **Database:** MySQL 8.x
* **AI Modules (In-house Custom Java):**
  * Collaborative/Content recommendation engine
  * Lexicon-based sentiment scoring NLP filter
  * Gradient Descent time-series forecasting regression model
  * intent-based NLP chat agent
  * Fraud heuristics behaviors detector
* **Integrations:** ZXing QR code generator & OpenPDF invoice builder

---

## Project Structure

```text
d:/Movie Bookking project/
├── database/
│   ├── schema.sql              # MySQL Tables structure definitions
│   └── data.sql                # Default seed datasets (admin, movies, shows)
├── backend/
│   ├── pom.xml                 # Maven dependency mappings
│   └── src/main/java/com/movie/booking/
│       ├── config/             # Spring Security and static handlers configurations
│       ├── security/           # JWT, filter chain and service overrides
│       ├── entity/             # Hibernate database object mappings
│       ├── repository/         # Spring Data JPA adapters
│       ├── service/            # Transact layers and core logistics logic
│       ├── controller/         # REST API gateways
│       ├── util/               # File uploads, PDF compile, QR codes
│       ├── ai/                 # Custom Java AI modules
│       └── BookingApplication  # Main Spring Boot startup
└── frontend/
    ├── angular.json            # Angular Workspace build directives
    ├── package.json            # Node dependency list
    ├── tsconfig.json           # Compiler rules
    └── src/
        ├── index.html          # Shell template page
        ├── styles.css          # Design system stylesheet
        ├── main.ts             # App bootloader
        └── app/
            ├── guards/         # CanActivate login & admin guards
            ├── interceptors/   # Auth header attachments interceptor
            ├── services/       # Api client interfaces
            └── pages/          # Custom standalone UI screens
```

---

## Entity Relationship (ER) Diagram

```mermaid
erDiagram
    users ||--o{ bookings : places
    users ||--o{ reviews : reviews
    users ||--o{ fraud_logs : triggers
    movies ||--o{ shows : screens
    movies ||--o{ reviews : receives
    theaters ||--o{ screens : contains
    screens ||--o{ shows : has
    shows ||--o{ seats : allocates
    shows ||--o{ bookings : lists
    bookings ||--|| payments : charges
    bookings ||--o{ seats : reserve
```

---

## UML Package & Architecture Class Diagram

```mermaid
classDiagram
    class BookingController {
        +bookTicket()
        +getBookingHistory()
        +cancelBooking()
        +downloadTicketPDF()
    }
    class BookingService {
        -BookingRepository bookingRepo
        -SeatRepository seatRepo
        -QRCodeGenerator qrGen
        -PDFTicketGenerator pdfGen
        -FraudDetector fraudDetector
        +bookTickets()
        +cancelBooking()
        +getTicketPDFBytes()
    }
    class FraudDetector {
        -BookingRepository bookingRepo
        -FraudLogRepository fraudRepo
        +checkBookingActivity()
    }
    class DemandPredictor {
        +predictShowDemand()
    }
    class SentimentAnalyzer {
        +analyze()
    }
    class RecommendationEngine {
        +recommend()
    }
    class ChatbotAssistant {
        +respond()
    }
    BookingController --> BookingService : delegates
    BookingService --> FraudDetector : checks behavior
    BookingService --> QRCodeGenerator : generates QR
    BookingService --> PDFTicketGenerator : generates PDF
```

---

## Installation & Setup Instructions

### 1. Database Setup
1. Launch your MySQL server instance.
2. Execute the commands in [database/schema.sql](file:///d:/Movie%20Bookking%20project/database/schema.sql) to create the schema `movie_booking_db` and tables.
3. Execute the commands in [database/data.sql](file:///d:/Movie%20Bookking%20project/database/data.sql) to seed default datasets.

### 2. Spring Boot Backend Setup
1. Navigate into the `backend/` directory.
2. Open `src/main/resources/application.properties` and verify your local MySQL database connection details:
   ```properties
   spring.datasource.username=YOUR_MYSQL_USER
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```
3. Make sure directory permissions are configured or let Spring Boot bootstrap directory creation for `D:/movie-booking/uploads/posters/` on startup.
4. Run the application from your terminal or IDE:
   ```bash
   mvn clean spring-boot:run
   ```
   The backend will bootstrap on port `8080` and output directory mapping updates.

### 3. Angular Frontend Setup
1. Navigate into the `frontend/` directory.
2. Install npm dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run start
   ```
4. Open your browser and navigate to `http://localhost:4200/`.

---

## Core Authentication Logins

The database is pre-seeded with two accounts for testing:
* **Admin Account:**
  * **Email:** `admin@cinema.com`
  * **Password:** `password123`
* **Standard User Account:**
  * **Email:** `user@cinema.com`
  * **Password:** `password123`

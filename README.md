# Production-Ready Enterprise Visitor Management System (VMS)

An enterprise-grade, multi-role Visitor Management System (VMS) built with **Java 21, Spring Boot 3.2, Spring Security 6, Spring Data MongoDB, JWT Authentication, ZXing QR Code Generation, OpenAPI 3.0**, and a modern **React + Tailwind CSS** frontend.

---

## Key Features & User Roles

### 1. User Roles & Access Control
- **Super Admin**: Complete system control, master data configuration, user management, and security audit logs.
- **Admin / Receptionist**: Visitor check-in/out, physical badge assignment, parking slot allocation, and pass printing.
- **Security Guard**: QR/Barcode scanning console, gate entry verification, vehicle entrance logging, and instant blacklist prohibition alerts.
- **Host Employee**: Receives visit requests, email notifications, 1-click Approve/Reject, and visitor pre-registration.
- **Self-Service Lobby Kiosk**: Touchscreen lobby check-in for walk-in visitors.

### 2. Core Modules
- **Authentication**: JWT Login, Refresh Token, Forgot Password with 6-digit OTP, Account Lockout after 5 failed attempts, BCrypt password encryption.
- **Master Data**: Department Management, Host Employee Directory, External Vendor Companies, Visitor Categories.
- **Visitor Lifecycle**: Registration -> Host Approval -> QR Code Pass Generation -> Security Gate Verification -> Badge Assignment -> Check-in -> Duration Tracking -> Check-out & Badge Return.
- **Blacklist Management**: Prevent prohibited entry with automated alert triggers on ID/Phone match.
- **Vehicle & Badge Management**: Real-time physical badge inventory and parked vehicle entry/exit logs.
- **Reports & Analytics**: Real-time metrics, 7-day throughput trends, purpose breakdown, and CSV/Excel exports.

---

## Project Structure

```text
Visitor Management System/
├── backend/
│   ├── src/main/java/com/vms/
│   │   ├── config/              # SecurityConfig, CorsConfig, OpenApiConfig
│   │   ├── controller/          # REST Controllers (Auth, Visitor, CheckIn, Security, etc.)
│   │   ├── dto/                 # Request/Response Data Transfer Objects
│   │   ├── entity/              # MongoDB Atlas Collections & Enums
│   │   ├── exception/           # Custom Exceptions & GlobalExceptionHandler
│   │   ├── repository/         # Spring Data MongoDB Repositories
│   │   ├── scheduler/          # @Scheduled Auto-expiration tasks
│   │   ├── security/           # JwtTokenProvider, JwtAuthenticationFilter, UserPrincipal
│   │   └── service/            # Business Logic & ZXing QR / Email Services
│   ├── src/test/java/com/vms/   # JUnit 5 & Mockito Unit Tests
│   ├── pom.xml                  # Maven Build Descriptor (Java 21)
│   └── Dockerfile               # Multi-stage Docker build
├── frontend/
│   ├── src/
│   │   ├── components/          # React UI Views & Modals (Dashboard, Kiosk, Badge, etc.)
│   │   ├── services/            # Axios API Client & Fallback Demo Store
│   │   ├── App.jsx              # Main Layout
│   │   └── index.css            # Tailwind & Glassmorphism Design Tokens
│   ├── package.json             # React 18 + Tailwind dependencies
│   ├── vite.config.js           # Vite Server & Proxy Config
│   └── Dockerfile               # Production Nginx Dockerfile
├── Postman_Collection.json      # Complete API Test Suite
├── docker-compose.yml           # Docker Orchestration (MongoDB + Backend + Frontend)
└── README.md                    # System Documentation
```

---

## Tech Stack & Dependencies

### Backend
- **Java 21**
- **Spring Boot 3.2.3**
- **Spring Data MongoDB** (MongoDB Atlas support)
- **Spring Security 6** (Stateless JWT FilterChain)
- **Spring Mail** (HTML Email Notifications)
- **ZXing 3.5.3** (QR Code Base64 Generator)
- **Springdoc OpenAPI 3.0 / Swagger UI**
- **Lombok & MapStruct**
- **JUnit 5 & Mockito**

### Database (MongoDB Atlas Collections)
1. `users`
2. `roles`
3. `departments`
4. `companies`
5. `employees`
6. `visitor_categories`
7. `visitors`
8. `visitor_passes`
9. `meetings`
10. `vehicles`
11. `blacklist`
12. `badges`
13. `notifications`
14. `audit_logs`
15. `login_logs`
16. `otp`
17. `refresh_tokens`

---

## Quick Start & Installation

### Option 1: Run with Docker Compose (Recommended)
```bash
docker-compose up --build
```
- **Backend API**: `http://localhost:8080`
- **Swagger Documentation**: `http://localhost:8080/swagger-ui.html`
- **Frontend App**: `http://localhost:5173` or `http://localhost`

### Option 2: Run Backend & Frontend Locally

#### 1. Start Backend (Java 21 + Maven)
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

#### 2. Start Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```

---

## Running Unit & Integration Tests

Execute full test suite in backend:
```bash
cd backend
mvn test
```

---

## Deployment Guide (Railway / Render / MongoDB Atlas)

1. **MongoDB Atlas**: Create a Cluster, obtain the connection URI `mongodb+srv://<username>:<password>@cluster0.mongodb.net/vms_db`, and set `MONGODB_URI` environment variable.
2. **Railway / Render**: Deploy `backend/Dockerfile` as a Web Service on Java 21, setting environment variables:
   - `MONGODB_URI`
   - `JWT_SECRET`
   - `CORS_ALLOWED_ORIGINS`
3. **Frontend Deployment**: Deploy `frontend/` to Vercel/Netlify or Render Static Web Site.

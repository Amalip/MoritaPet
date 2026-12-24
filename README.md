# MoritaPet CRM 🐾

![Backend CI](https://github.com/Amalip/MoritaPet/actions/workflows/backend-ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20Server-Docker-CC2927?logo=microsoftsqlserver&logoColor=white)

A **multi-tenant** veterinary CRM built by **MoritaSoft** to manage clinics, pet owners, pets, and staff—architected for appointment scheduling and automated WhatsApp Business reminders.

---

## Architecture & Key Engineering Decisions

* **Multi-Tenancy via `company_id`:** All domain resources (`owners`, `pets`, `users`) are strictly isolated at the repository and service layers using the `companyId` claim extracted from the authenticated user's JWT.
* **Stateless JWT Security (JJWT 0.13.0):** Authentication via `Authorization: Bearer <token>`, `BCrypt` password hashing, explicit CORS configuration for the web client, and role-based access control (`SUPER_ADMIN`, `ADMIN`, `STAFF`) enforced with `@EnableMethodSecurity`.
* **Consistent API Contracts & Error Handling:** Immutable Java `record` DTOs, standardized pagination (`PagedResponse<T>`) with safe page-size caps, and RFC 9457 error responses (`application/problem+json`).
* **Versioned Schema & Query Performance:** Database migrations managed with **Flyway** (`V1`–`V4`) and `@EntityGraph` fetch optimization to prevent N+1 query issues.
* **Continuous Integration (CI):** GitHub Actions workflow with Maven dependency caching, JUnit test reporting, **JaCoCo** code coverage artifacts, and weekly **Dependabot** security updates.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 25, Spring Boot, Spring Security, Spring Data JPA |
| **Database** | Microsoft SQL Server, Flyway |
| **Authentication** | JWT (JJWT 0.13.0), BCrypt |
| **Testing & Quality** | JUnit 5, Mockito, MockMvc (`@WebMvcTest`), JaCoCo |
| **CI / DevOps** | GitHub Actions, Dependabot, Docker |
| **Frontend *(In Progress)*** | React, TypeScript, Vite, Material UI |

---

## Repository Structure

```text
.
├── .github/
│   ├── workflows/backend-ci.yml   # CI pipeline (Maven + JUnit + JaCoCo)
│   └── dependabot.yml             # Automated dependency & Actions updates
├── Backend-JAVA/                  # Spring Boot REST API
│   ├── src/main/java/.../
│   │   ├── auth/                  # Login, /me, JwtService, SecurityConfig
│   │   ├── companies/             # Company entity & multi-tenant branding
│   │   ├── users/                 # Roles & paginated staff management
│   │   ├── owners/                # Pet owner management
│   │   ├── pets/                  # Pet management
│   │   ├── utils/                 # PagedResponse, constants & global exception handling
│   │   └── config/                # DevDataSeeder
│   └── src/main/resources/db/migration/
├── DB/                           # Local SQL Server container
│   ├── docker-compose.yml        # SQL Server 2022 service
│   └── .env.example              # SQL Server password template
└── postman/                       # Ready-to-use Postman collection
```

---

## Quick Start (Local)

### Prerequisites
* Java 25 (JDK)
* Docker (for SQL Server) or a local SQL Server instance

### 1. Configure the SQL Server Password
Copy the example environment file inside `DB/` and set your local SQL Server password:
```bash
cp DB/.env.example DB/.env
```

### 2. Start SQL Server
```bash
cd DB && docker compose up -d
```

### 3. Create the Database
Create the `moritapet` database inside the running SQL Server container:
```bash
docker compose exec -T sqlserver /bin/bash -c '
  until /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -C -Q "SELECT 1" >/dev/null 2>&1; do sleep 2; done
  /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -C -Q "CREATE DATABASE moritapet"
'
```

### 4. Configure the Backend Environment
Copy the example environment file inside `Backend-JAVA/` and use the same SQL Server password configured in `DB/.env`:
```bash
cp Backend-JAVA/.env.example Backend-JAVA/.env
```

### 5. Run the API
```bash
cd Backend-JAVA
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
When running under the `dev` profile, `DevDataSeeder` automatically seeds a sample clinic (`MoritaTest`) and an admin account if the database is empty:
* **Username:** `Amalip`
* **Password:** `admin123`

### 6. Run Tests & Coverage Report
```bash
cd Backend-JAVA
./mvnw clean verify
```
The JaCoCo HTML coverage report is generated at `Backend-JAVA/target/site/jacoco/index.html`.

---

## Core API Endpoints

> The full request collection is available in the [`postman/`](./postman) directory.

| Module | Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/v1/auth/login` | Public | Authenticates user and returns JWT + clinic branding |
| **Auth** | `GET` | `/api/v1/auth/me` | Authenticated | Returns the current user and clinic summary |
| **Users** | `GET` | `/api/v1/users` | `ADMIN`, `SUPER_ADMIN` | Paginated list of company users |
| **Owners** | `GET / POST` | `/api/v1/owners` | Authenticated | Paginated list and creation of pet owners |
| **Owners** | `GET` | `/api/v1/owners?phoneNumber=...` | Authenticated | Find an owner by phone number |
| **Owners** | `PUT` | `/api/v1/owners/{id}` | Authenticated | Update an owner |
| **Owners** | `PATCH` | `/api/v1/owners/{id}/visit` | Authenticated | Record the owner's latest visit |
| **Pets** | `GET / POST` | `/api/v1/pets` | Authenticated | Paginated list and creation of pets |
| **Pets** | `GET` | `/api/v1/pets?ownerId=...` | Authenticated | Paginated list of pets by owner |
| **Pets** | `GET` | `/api/v1/pets/{id}` | Authenticated | Get pet details |
| **Pets** | `PUT` | `/api/v1/pets/{id}` | Authenticated | Update a pet |

Paginated endpoints accept `page`, `size`, and `sort`. `size` defaults to `25` and is capped at `100`.

---

## Roadmap

- [x] Multi-tenant database schema with Flyway (`companies`, `users`, `owners`, `pets`)
- [x] Stateless JWT authentication, RBAC, and CORS configuration
- [x] Uniform pagination and unit/web test suites
- [x] CI pipeline with GitHub Actions, JUnit Reporter, JaCoCo, and Dependabot
- [ ] Frontend in React + TypeScript + Material UI with dynamic per-clinic theming
- [ ] Appointment scheduling and automated WhatsApp Business reminders

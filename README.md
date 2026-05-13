# PetroRwanda FSMS — Fuel Station Management System

A full-stack web application for managing fuel station operations at PetroRwanda, built with Spring Boot and React.

---

## Tech Stack

| Layer    | Technology                                      |
|----------|-------------------------------------------------|
| Frontend | React 19, TypeScript, TanStack Router, Tailwind CSS, Recharts |
| Backend  | Java 17, Spring Boot 3.4, Spring Security       |
| Database | SQLite (persistent via Docker volume)           |
| Reports  | iText PDF 8                                     |
| Deploy   | Docker, Docker Compose, Nginx                   |

---

## Features

- **Authentication** — Secure login with Spring Security
- **Dashboard** — Real-time overview with charts and alerts
- **Fuel Stock** — Track fuel inventory levels with low-stock observer alerts
- **Sales** — Record and manage fuel sales transactions
- **Stations** — Manage fuel station data
- **Reports** — Generate and export PDF reports
- **Observer Pattern** — Automatic alerts to managers and suppliers when stock is low

---

## Project Structure

```
fsms-petrorwanda/
├── backend/          # Spring Boot REST API
│   └── src/main/java/com/petrorwanda/fsms/
│       ├── controller/   # AuthController, FuelController, SaleController, ReportsController
│       ├── service/      # Business logic
│       ├── repository/   # SQLite data access
│       ├── model/        # Employee, Fuel, Sale, Supplier, User
│       └── observer/     # Stock alert observers
├── frontend/         # React + TanStack Start SPA
│   └── src/
│       ├── routes/       # dashboard, fuel-stock, sales, stations, reports, login
│       ├── components/   # Reusable UI components (Radix UI + shadcn)
│       └── hooks/        # Custom React hooks
└── docker-compose.yml
```

---

## Getting Started

### Prerequisites

- [Docker](https://www.docker.com/) and Docker Compose
- Or: Java 17 + Maven, and Node.js 18+ for local development

### Run with Docker (recommended)

```bash
docker-compose up --build
```

| Service  | URL                    |
|----------|------------------------|
| Frontend | http://localhost       |
| Backend  | http://localhost:8080  |

The SQLite database is persisted in a named Docker volume (`fsms-data`) and survives container restarts.

```bash
# Run in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop
docker-compose down
```

### Run Locally

**Backend:**
```bash
cd backend
mvn clean package
java -jar target/fsms.jar
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

Frontend dev server runs on `http://localhost:5173` and proxies API calls to `http://localhost:8080`.

---

## Environment Variables

| Variable   | Default            | Description                        |
|------------|--------------------|------------------------------------|
| `DB_PATH`  | `/app/data/fsms.db`| Path to the SQLite database file   |
| `JAVA_OPTS`| `-Djava.awt.headless=true` | JVM options               |

---

## API Endpoints

| Method | Path                        | Description                    |
|--------|-----------------------------|--------------------------------|
| POST   | `/api/auth/login`           | Authenticate a user            |
| POST   | `/api/auth/logout`          | End the current session        |
| GET    | `/api/fuels`                | List all fuel stock            |
| GET    | `/api/fuels/{id}`           | Get a single fuel by ID        |
| POST   | `/api/fuels`                | Add a new fuel product         |
| PUT    | `/api/fuels/{id}`           | Update a fuel product          |
| DELETE | `/api/fuels/{id}`           | Delete a fuel product          |
| GET    | `/api/fuels/low-stock`      | List fuels below reorder level |
| GET    | `/api/sales`                | List all sales                 |
| POST   | `/api/sales`                | Record a new sale              |
| GET    | `/api/stations/summary`     | Station operational summary    |
| GET    | `/api/stations/employees`   | List active station employees  |
| GET    | `/api/stations/suppliers`   | List registered suppliers      |
| GET    | `/api/reports/sales/pdf`    | Download sales report as PDF   |
| GET    | `/api/reports/sales/csv`    | Download sales report as CSV   |

---

## Running Tests

```bash
cd backend
mvn test
```

Test reports are generated in `backend/target/surefire-reports/`.

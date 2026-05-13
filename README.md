# PetroRwanda FSMS — Fuel Station Management System

**Course:** SENG 8240 — Best Programming Practices and Design Patterns
**Instructor:** RUTARINDWA JEAN PIERRE
**Project Type:** Full-Stack Web Application — Fuel Station Management System

---

## 1. Case Study & Problem Statement

### Background

PetroRwanda is a fuel distribution company operating multiple fuel stations across Rwanda. Before this system, all fuel stock tracking, sales recording, and supplier coordination were done manually using paper registers and spreadsheets. This approach led to frequent stockouts, delayed supplier orders, inaccurate sales records, and no real-time visibility into station operations.

### Problem Statement

PetroRwanda's manual fuel management process suffers from five critical problems:

1. **No real-time stock visibility** — Station managers cannot see current fuel levels without physically checking tanks, causing undetected stockouts.
2. **Delayed supplier reordering** — Reorder requests are made manually and often too late, resulting in station downtime.
3. **Inaccurate sales records** — Paper-based sales logs are error-prone, hard to audit, and cannot be aggregated across stations.
4. **No centralized employee management** — Employee assignments and roles are tracked in disconnected spreadsheets.
5. **No automated reporting** — Generating sales or stock reports requires hours of manual data compilation.

### Proposed Solution

The PetroRwanda Fuel Station Management System (FSMS) is a full-stack web application that:

- Provides a real-time dashboard showing fuel stock levels, sales totals, and low-stock alerts
- Automatically notifies managers and triggers supplier reorder requests when stock falls below the reorder threshold (Observer Pattern)
- Records all sales transactions with employee attribution and payment method tracking
- Manages employee and supplier data centrally
- Generates downloadable PDF and CSV reports on demand
- Enforces role-based access control via Spring Security session authentication

---

## 2. Functional Diagram

The system is organized into five functional modules that interact through a REST API:

```
┌─────────────────────────────────────────────────────────────────┐
│                        BROWSER (React SPA)                      │
│                                                                 │
│  ┌──────────┐  ┌───────────┐  ┌────────┐  ┌──────────────────┐ │
│  │Dashboard │  │ Fuel Stock│  │ Sales  │  │Stations│ Reports │ │
│  └────┬─────┘  └─────┬─────┘  └───┬────┘  └────────┴─────────┘ │
│       └──────────────┴────────────┴──────────── Axios (HTTPS)  │
└─────────────────────────────────────────────────────────────────┘
                              │
                    ┌─────────▼──────────┐
                    │  Spring Boot API   │
                    │  (Port 8080)       │
                    │                   │
                    │  SecurityConfig    │
                    │  (Session Auth)    │
                    │                   │
                    │  Controllers:      │
                    │  - AuthController  │
                    │  - FuelController  │
                    │  - SaleController  │
                    │  - StationController│
                    │  - ReportsController│
                    │                   │
                    │  Services:         │
                    │  - FuelService ────┼──► Observer Pattern
                    │    (StockSubject)  │    ManagerAlertObserver
                    │                   │    SupplierOrderObserver
                    │  Repositories:     │    DashboardObserver
                    │  - FuelRepository  │
                    │  - SaleRepository  │
                    │  - EmployeeRepo    │
                    │  - SupplierRepo    │
                    └─────────┬──────────┘
                              │
                    ┌─────────▼──────────┐
                    │  DatabaseManager   │
                    │  (Singleton)       │
                    │  SQLite Database   │
                    └────────────────────┘
```

**Data Flow:**
1. User logs in → Spring Security creates HTTP session → session cookie sent with all subsequent requests
2. Frontend fetches data via Axios with `withCredentials: true`
3. FuelService checks stock after every sale → if stock < reorderLevel → notifies all registered observers
4. Observers independently log alerts, simulate supplier orders, and record dashboard notifications
5. Reports module queries sales data and generates PDF/CSV via iText

---

## 3. UML Diagrams

### 3.1 Use Case Diagram

**Actors:**
- **Station Manager** — Primary user, full system access
- **Supplier** — External actor, receives automated reorder notifications
- **System** — Automated actor for observer-triggered actions

**Use Cases:**

```
                        PetroRwanda FSMS
    ┌──────────────────────────────────────────────────────┐
    │                                                      │
    │   (Login)                                            │
    │   (View Dashboard)                                   │
    │   (View Fuel Stock)                                  │
    │   (Add Fuel Product)                                 │
    │   (Update Fuel Stock)                                │
    │   (Delete Fuel Product)                              │
    │   (Record Sale)                                      │
    │   (View Sales History)                               │
    │   (View Station Summary)                             │
    │   (View Employees)                                   │
    │   (View Suppliers)                                   │
    │   (Generate PDF Report)                              │
    │   (Generate CSV Report)                              │
    │   (Receive Low-Stock Alert) ◄── «extend»             │
    │   (Trigger Supplier Reorder) ◄── «extend»            │
    │                                                      │
    └──────────────────────────────────────────────────────┘

Station Manager ──► Login
Station Manager ──► View Dashboard
Station Manager ──► View Fuel Stock
Station Manager ──► Add Fuel Product
Station Manager ──► Update Fuel Stock
Station Manager ──► Delete Fuel Product
Station Manager ──► Record Sale
Station Manager ──► View Sales History
Station Manager ──► View Station Summary
Station Manager ──► View Employees
Station Manager ──► View Suppliers
Station Manager ──► Generate PDF Report
Station Manager ──► Generate CSV Report

Update Fuel Stock ──«include»──► Receive Low-Stock Alert
Record Sale ──«include»──► Receive Low-Stock Alert
Receive Low-Stock Alert ──«extend»──► Trigger Supplier Reorder

Supplier ◄── Trigger Supplier Reorder
System ──► Trigger Supplier Reorder
```

---

### 3.2 Class Diagram

**Domain Models:**

```
┌─────────────────────┐        ┌─────────────────────────┐
│        Fuel         │        │          Sale           │
├─────────────────────┤        ├─────────────────────────┤
│ - id: int           │        │ - id: int               │
│ - name: String      │        │ - fuelId: int           │
│ - fuelType: String  │        │ - employeeId: int       │
│ - pricePerLiter:    │        │ - quantityLiters: double│
│     double          │        │ - totalAmount: double   │
│ - stockLiters:      │        │ - paymentMethod: String │
│     double          │        │ - saleDate: String      │
│ - reorderLevel:     │        │ - fuelName: String      │
│     double          │        │ - employeeName: String  │
├─────────────────────┤        └─────────────────────────┘
│ + isLowStock():     │                   │
│     boolean         │                   │ fuelId → Fuel.id
└─────────────────────┘                   │
          │                               │
          │ managed by                    │ recorded by
          ▼                               ▼
┌─────────────────────┐        ┌─────────────────────────┐
│     FuelService     │        │       Employee          │
│  «StockSubject»     │        ├─────────────────────────┤
├─────────────────────┤        │ - id: int               │
│ - observers: List   │        │ - firstName: String     │
│ - fuelRepo          │        │ - lastName: String      │
│ - saleRepo          │        │ - role: String          │
├─────────────────────┤        │ - salary: double        │
│ + registerObserver()│        │ - isActive: boolean     │
│ + removeObserver()  │        └─────────────────────────┘
│ + notifyObservers() │
│ + deductStock()     │        ┌─────────────────────────┐
│ + updateFuel()      │        │        Supplier         │
└─────────────────────┘        ├─────────────────────────┤
          │                    │ - id: int               │
          │ notifies           │ - companyName: String   │
          ▼                    │ - contactPerson: String │
┌─────────────────────┐        │ - phone: String         │
│   «interface»       │        │ - fuelTypes: String     │
│   StockObserver     │        └─────────────────────────┘
├─────────────────────┤
│ + update(fuelName,  │        ┌─────────────────────────┐
│   currentStock,     │        │          User           │
│   reorderLevel)     │        ├─────────────────────────┤
└─────────────────────┘        │ - id: int               │
          △                    │ - username: String      │
          │ implements         │ - password: String      │
    ┌─────┴──────┐             │ - role: String          │
    │            │             └─────────────────────────┘
    ▼            ▼
┌──────────┐ ┌──────────────────┐ ┌─────────────────────┐
│ Manager  │ │SupplierOrder     │ │  Dashboard          │
│ Alert    │ │Observer          │ │  Observer           │
│ Observer │ ├──────────────────┤ ├─────────────────────┤
├──────────┤ │ + update()       │ │ - alertLog: List    │
│ +update()│ │ (logs WARNING,   │ │ + update()          │
│ (logs    │ │  simulates 1000L │ │ + getAlertLog()     │
│  SEVERE) │ │  reorder)        │ │ + clearAlerts()     │
└──────────┘ └──────────────────┘ └─────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    DatabaseManager                      │
│                     «Singleton»                         │
├─────────────────────────────────────────────────────────┤
│ - instance: DatabaseManager  (volatile)                 │
│ - connection: Connection                                │
├─────────────────────────────────────────────────────────┤
│ + getInstance(): DatabaseManager  (double-checked lock) │
│ + getConnection(): Connection                           │
│ + initializeDatabase()                                  │
│ + seedDefaultData()                                     │
└─────────────────────────────────────────────────────────┘
```

**Design Patterns Applied:**
- **Singleton** — `DatabaseManager` uses double-checked locking with `volatile` instance field
- **Observer** — `FuelService` (Subject) notifies 3 concrete observers on low-stock events

---

### 3.3 Activity Diagram — Record a Sale

```
        [Station Manager]                    [System]

             START
               │
               ▼
       Navigate to Sales Page
               │
               ▼
       Select Fuel Type
               │
               ▼
       Enter Quantity (Liters)
               │
               ▼
       Select Payment Method
               │
               ▼
       Click "Record Sale"
               │
               ▼
    ┌──────────────────────┐
    │  Validate Input      │
    │  (quantity > 0,      │
    │   fuel selected)     │
    └──────────┬───────────┘
               │
        ┌──────▼──────┐
        │  Valid?     │
        └──┬──────┬───┘
           │ NO   │ YES
           ▼      ▼
      Show Error  POST /api/sales
      Message          │
           │           ▼
           │    SaleController.recordSale()
           │           │
           │           ▼
           │    FuelService.deductStock()
           │           │
           │           ▼
           │    Update stockLiters in DB
           │           │
           │           ▼
           │    ┌──────────────────┐
           │    │ stock <          │
           │    │ reorderLevel?    │
           │    └──┬───────────┬───┘
           │       │ YES       │ NO
           │       ▼           │
           │  notifyObservers() │
           │       │           │
           │  ┌────┴────┐      │
           │  │         │      │
           ▼  ▼         ▼      ▼
      ManagerAlert  SupplierOrder  DashboardObserver
      Observer      Observer       records alert
      logs SEVERE   logs WARNING   in alertLog
                    simulates
                    1000L reorder
                         │
                         ▼
                  Return 200 OK + Sale
                         │
                         ▼
                  Frontend updates
                  sales table
                         │
                         ▼
                        END
```

---

### 3.4 Sequence Diagram — Login & Authenticated Request

```
Browser          React Frontend       Spring Boot API      DatabaseManager
   │                   │                    │                    │
   │  Enter credentials│                    │                    │
   │──────────────────►│                    │                    │
   │                   │ POST /api/auth/login│                   │
   │                   │ {username, password}│                   │
   │                   │───────────────────►│                    │
   │                   │                    │ getConnection()    │
   │                   │                    │───────────────────►│
   │                   │                    │◄───────────────────│
   │                   │                    │ SELECT * FROM users│
   │                   │                    │  WHERE username=?  │
   │                   │                    │ (PreparedStatement)│
   │                   │                    │                    │
   │                   │                    │ Validate password  │
   │                   │                    │                    │
   │                   │                    │ Register auth token│
   │                   │                    │ in SecurityContext │
   │                   │                    │                    │
   │                   │◄───────────────────│                    │
   │                   │ 200 OK             │                    │
   │                   │ Set-Cookie:        │                    │
   │                   │  JSESSIONID=...    │                    │
   │                   │                    │                    │
   │                   │ Store user in      │                    │
   │                   │ Zustand (localStorage)                  │
   │                   │                    │                    │
   │  Redirect to      │                    │                    │
   │  /dashboard       │                    │                    │
   │◄──────────────────│                    │                    │
   │                   │                    │                    │
   │  [Later request]  │                    │                    │
   │                   │ GET /api/fuels      │                    │
   │                   │ Cookie: JSESSIONID=│                    │
   │                   │───────────────────►│                    │
   │                   │                    │ SecurityConfig     │
   │                   │                    │ validates session  │
   │                   │                    │                    │
   │                   │                    │ SELECT * FROM fuels│
   │                   │                    │───────────────────►│
   │                   │                    │◄───────────────────│
   │                   │◄───────────────────│                    │
   │                   │ 200 OK [Fuel[]]    │                    │
   │◄──────────────────│                    │                    │
   │  Render fuel table│                    │                    │
```

---

### 3.5 Component Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Docker Compose                              │
│                                                                     │
│  ┌──────────────────────────────┐  ┌──────────────────────────────┐ │
│  │     frontend (Nginx)         │  │     backend (JVM)            │ │
│  │     Port 80                  │  │     Port 8080                │ │
│  │                              │  │                              │ │
│  │  ┌────────────────────────┐  │  │  ┌────────────────────────┐ │ │
│  │  │   React SPA Bundle     │  │  │  │   Spring Boot App      │ │ │
│  │  │                        │  │  │  │                        │ │ │
│  │  │  ┌──────────────────┐  │  │  │  │  ┌──────────────────┐ │ │ │
│  │  │  │ TanStack Router  │  │  │  │  │  │  SecurityConfig  │ │ │ │
│  │  │  │ Routes:          │  │  │  │  │  │  (Session Auth)  │ │ │ │
│  │  │  │ /login           │  │  │  │  │  └──────────────────┘ │ │ │
│  │  │  │ /dashboard       │  │  │  │  │                        │ │ │
│  │  │  │ /fuel-stock      │  │  │  │  │  ┌──────────────────┐ │ │ │
│  │  │  │ /sales           │  │  │  │  │  │  Controllers     │ │ │ │
│  │  │  │ /stations        │  │  │  │  │  │  Auth / Fuel /   │ │ │ │
│  │  │  │ /reports         │  │  │  │  │  │  Sale / Station /│ │ │ │
│  │  │  └──────────────────┘  │  │  │  │  │  Reports         │ │ │ │
│  │  │                        │  │  │  │  └──────────────────┘ │ │ │
│  │  │  ┌──────────────────┐  │  │  │  │                        │ │ │
│  │  │  │  Axios (api.ts)  │  │  │  │  │  ┌──────────────────┐ │ │ │
│  │  │  │  withCredentials │◄─┼──┼──┼─►│  │  FuelService     │ │ │ │
│  │  │  │  401 → /login    │  │  │  │  │  │  «StockSubject»  │ │ │ │
│  │  │  └──────────────────┘  │  │  │  │  └────────┬─────────┘ │ │ │
│  │  │                        │  │  │  │           │ notifies  │ │ │
│  │  │  ┌──────────────────┐  │  │  │  │  ┌────────▼─────────┐ │ │ │
│  │  │  │  Zustand Store   │  │  │  │  │  │    Observers     │ │ │ │
│  │  │  │  (auth.ts)       │  │  │  │  │  │  Manager Alert   │ │ │ │
│  │  │  │  localStorage    │  │  │  │  │  │  Supplier Order  │ │ │ │
│  │  │  └──────────────────┘  │  │  │  │  │  Dashboard       │ │ │ │
│  │  └────────────────────────┘  │  │  │  └──────────────────┘ │ │ │
│  └──────────────────────────────┘  │  │                        │ │ │
│                                    │  │  ┌──────────────────┐  │ │ │
│  ┌─────────────────────────────┐   │  │  │  Repositories    │  │ │ │
│  │  Nginx Config               │   │  │  │  Fuel / Sale /   │  │ │ │
│  │  / → React SPA              │   │  │  │  Employee /      │  │ │ │
│  │  /api → proxy :8080         │   │  │  │  Supplier / User │  │ │ │
│  └─────────────────────────────┘   │  │  └────────┬─────────┘  │ │ │
│                                    │  │           │            │ │ │
└────────────────────────────────────┘  │  ┌────────▼─────────┐  │ │ │
                                        │  │ DatabaseManager  │  │ │ │
                                        │  │  «Singleton»     │  │ │ │
                                        │  └────────┬─────────┘  │ │ │
                                        │           │            │ │ │
                                        └───────────┼────────────┘ │ │
                                                    │              │ │
                                        ┌───────────▼────────────┐ │ │
                                        │   fsms-data (Volume)   │ │ │
                                        │   fsms.db (SQLite)     │ │ │
                                        └────────────────────────┘ │ │
                                                                    │ │
                                                                    └─┘
```

---

## 4. Design Patterns

### 4.1 Singleton Pattern — DatabaseManager

`DatabaseManager` ensures only one database connection exists throughout the application lifecycle. It uses **double-checked locking** with a `volatile` instance field to guarantee thread safety without the overhead of synchronizing every call.

```java
// Double-checked locking — thread-safe, performant
public static DatabaseManager getInstance() {
    if (instance == null) {
        synchronized (DatabaseManager.class) {
            if (instance == null) {
                instance = new DatabaseManager();
            }
        }
    }
    return instance;
}
```

**Why:** SQLite does not support concurrent connections well. A single shared connection with WAL mode enabled prevents database locking errors under concurrent HTTP requests.

### 4.2 Observer Pattern — Stock Alert System

`FuelService` implements `StockSubject` and maintains a list of `StockObserver` instances. After every stock-modifying operation, it checks if stock has fallen below the reorder level and calls `notifyObservers()`.

```
StockSubject (interface)          StockObserver (interface)
  registerObserver()                update(fuelName, stock, reorderLevel)
  removeObserver()                        △
  notifyObservers()                       │ implements
        △                         ┌───────┼───────────┐
        │ implements               │       │           │
   FuelService              ManagerAlert  SupplierOrder  Dashboard
   (concrete subject)       Observer      Observer       Observer
```

**Why:** Decouples the stock management logic from the notification logic. New alert types (e.g., SMS, email) can be added by implementing `StockObserver` without modifying `FuelService`.

---

## 5. Tech Stack

| Layer    | Technology                                                        |
|----------|-------------------------------------------------------------------|
| Frontend | React 19, TypeScript, TanStack Router, Tailwind CSS, Recharts    |
| Backend  | Java 17, Spring Boot 3.4, Spring Security                        |
| Database | SQLite (persistent via Docker volume)                            |
| Reports  | iText PDF 8                                                      |
| Deploy   | Docker, Docker Compose, Nginx                                    |

---

## 6. Features

- **Authentication** — Spring Security session-based login with `HttpServletRequest` context registration
- **Dashboard** — Real-time KPIs: total fuel types, total sales, revenue, low-stock count
- **Fuel Stock** — Full CRUD for fuel products with low-stock threshold tracking
- **Sales** — Record sales transactions with automatic stock deduction
- **Stations** — View employees, suppliers, and station operational summary
- **Reports** — Generate and download PDF and CSV sales reports via iText
- **Observer Alerts** — Automatic manager alerts and supplier reorder simulation on low stock

---

## 7. Project Structure

```
fsms-petrorwanda/
├── backend/
│   └── src/main/java/com/petrorwanda/fsms/
│       ├── controller/       # AuthController, FuelController, SaleController,
│       │                     # StationController, ReportsController
│       ├── service/          # FuelService (StockSubject), SaleService
│       ├── repository/       # FuelRepository, SaleRepository,
│       │                     # EmployeeRepository, SupplierRepository, UserRepository
│       ├── model/            # Fuel, Sale, Employee, Supplier, User
│       ├── observer/         # StockObserver, StockSubject,
│       │                     # ManagerAlertObserver, SupplierOrderObserver, DashboardObserver
│       ├── database/         # DatabaseManager (Singleton)
│       ├── SecurityConfig.java
│       └── WebConfig.java    # CORS configuration
├── frontend/
│   └── src/
│       ├── routes/           # login, dashboard, fuel-stock, sales, stations, reports
│       ├── components/       # Reusable UI (Radix UI + shadcn/ui)
│       ├── hooks/            # Custom React hooks
│       └── lib/              # api.ts (Axios), auth.ts (Zustand)
├── docker-compose.yml
└── README.md
```

---

## 8. Getting Started

### Prerequisites

- [Docker](https://www.docker.com/) and Docker Compose
- Or: Java 17 + Maven, and Node.js 18+

### Run with Docker (recommended)

```bash
docker-compose up --build
```

| Service  | URL                   |
|----------|-----------------------|
| Frontend | http://localhost      |
| Backend  | http://localhost:8080 |

The SQLite database is persisted in a named Docker volume (`fsms-data`) and survives container restarts.

```bash
docker-compose up -d       # Run in background
docker-compose logs -f     # View logs
docker-compose down        # Stop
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

**Default credentials:** `admin` / `admin123`

---

## 9. Environment Variables

| Variable    | Default                    | Description                      |
|-------------|----------------------------|----------------------------------|
| `DB_PATH`   | `/app/data/fsms.db`        | Path to the SQLite database file |
| `JAVA_OPTS` | `-Djava.awt.headless=true` | JVM options                      |

---

## 10. API Endpoints

| Method | Path                      | Description                    |
|--------|---------------------------|--------------------------------|
| POST   | `/api/auth/login`         | Authenticate a user            |
| POST   | `/api/auth/logout`        | End the current session        |
| GET    | `/api/fuels`              | List all fuel stock            |
| GET    | `/api/fuels/{id}`         | Get a single fuel by ID        |
| POST   | `/api/fuels`              | Add a new fuel product         |
| PUT    | `/api/fuels/{id}`         | Update a fuel product          |
| DELETE | `/api/fuels/{id}`         | Delete a fuel product          |
| GET    | `/api/fuels/low-stock`    | List fuels below reorder level |
| GET    | `/api/sales`              | List all sales                 |
| POST   | `/api/sales`              | Record a new sale              |
| GET    | `/api/stations/summary`   | Station operational summary    |
| GET    | `/api/stations/employees` | List active station employees  |
| GET    | `/api/stations/suppliers` | List registered suppliers      |
| GET    | `/api/reports/sales/pdf`  | Download sales report as PDF   |
| GET    | `/api/reports/sales/csv`  | Download sales report as CSV   |

---

## 11. Running Tests

```bash
cd backend
mvn test
```

**Result: 40/40 tests pass — BUILD SUCCESS**

Test coverage includes:
- TC-001 to TC-010: DatabaseManager Singleton behavior
- TC-011 to TC-020: FuelService CRUD and stock deduction
- TC-021 to TC-030: Observer pattern notification logic
- TC-031 to TC-040: Controller endpoint and authentication tests

Test reports: `backend/target/surefire-reports/`

---

## 12. Security

- All `/api/**` endpoints require an authenticated session except `/api/auth/login`
- Passwords are validated server-side; unauthenticated requests receive `401 Unauthorized` JSON (no redirect)
- SQL injection is prevented throughout via `PreparedStatement` (no string concatenation in queries)
- CSRF is disabled (stateless SPA with session cookie + `SameSite` policy)
- CORS is restricted to `http://localhost` and `http://localhost:5173` with `allowCredentials: true`

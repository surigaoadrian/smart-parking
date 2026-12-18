# Parking Management System (Smart Parking)

## Student Information

| | |
|---|---|
| **Full Name** | Adrian Surigao |
| **Course and Year** | MIT-1 |
| **Class Number** | CCS670 |
| **Subject** | Object-Oriented Software Development – Individual Capstone Project |

## Project Overview

The **Parking Management System (Smart Parking)** is a web-based parking management solution designed to help parking facilities such as malls, commercial establishments, and managed parking areas handle vehicle entry, slot assignment, parking duration tracking, fee calculation, payment, and vehicle exit.

The system is intended to reduce manual parking operations and make parking transactions more organized, accurate, and easier to monitor. Drivers do not need to create accounts or log in. Parking operations are handled through the system by authorized parking personnel or administrators.

The project follows object-oriented design principles and uses a layered architecture in the backend to separate request handling, business logic, and database access.

## Objectives

The project aims to:

- Provide an organized way to register vehicles entering the parking area.
- Automatically identify and assign an available parking slot.
- Track the duration of each active parking session.
- Calculate parking fees based on the configured parking rates.
- Record payment information and release parking slots after checkout.
- Allow parking personnel to monitor active parking sessions and slot availability.
- Provide a configurable parking lot layout and parking rate settings.
- Apply object-oriented programming principles through well-defined classes, responsibilities, and relationships.
- Maintain parking records using a relational database.

## Target Users / Stakeholders

The primary users and stakeholders of the system are:

- **Driver** – enters the parking facility, receives a parking ticket, pays the required fee, and exits.
- **Parking Attendant / Administrator** – operates and manages the parking system, monitors available and occupied slots, processes parking transactions, and manages parking configuration.
- **Parking Management** – benefits from organized records, parking utilization information, and payment tracking.
- **System** – performs automated processes such as slot assignment, duration tracking, fee calculation, and slot release.

## Key Features

### Vehicle Entry

- Register the vehicle plate number and vehicle type.
- Find an available parking slot based on the required slot type.
- Assign the selected parking slot.
- Mark the assigned slot as occupied.
- Generate a parking ticket with an entry timestamp.

### Parking Slot Management

- Display available and occupied parking slots.
- Support different slot types such as:
  - Standard
  - Motorcycle
  - PWD
- Mark unavailable slots as out of service.
- Release parking slots after a completed parking transaction.

### Active Parking Sessions

- Display active parking tickets.
- Show the assigned slot, vehicle plate number, ticket number, and parking duration.
- Allow parking personnel to locate and monitor active sessions.

### Duration and Fee Calculation

- Track parking duration using the recorded entry and exit times.
- Calculate the parking fee based on configured rates.
- Support a configurable first-hour rate.
- Support a configurable succeeding-hour rate.
- Detect vehicles that have exceeded the configured overstay threshold.

### Payment and Checkout

- Support payment methods such as:
  - Cash
  - GCash
  - Card
- Generate a receipt number for successful payments.
- Mark the parking ticket as completed after successful payment.
- Record the exit time.
- Release the assigned parking slot for reuse.

### Lot Configuration

- Configure the parking slot layout.
- Configure parking slot types.
- Configure first-hour and succeeding-hour rates.
- Configure the overstay threshold.
- Manage unavailable or closed parking slots.

### Administration

- Drivers/customers do not need to create an account or log in.
- Staff sign in with a username and password. There are two roles:
  - **Attendant** – handles vehicle entry, active sessions, payment and exit.
  - **Admin** – everything an attendant can do, plus lot settings, staff accounts and reports.
- The first admin account is created automatically on a new database (see setup step 3).
- Admins can create, edit, deactivate and delete staff accounts and reset their passwords.
- Changing or resetting a password signs that account out of its other sessions.
- Sessions end 8 hours after login.

### Ticket Voiding

- Staff can void a ticket that was issued by mistake, with a reason.
- A ticket voided within the configured void window counts as ₱0 waived.
- A ticket cannot be both paid and voided.

### Reports (Admin)

- Revenue, payments, tickets issued and voided tickets for a chosen period (today, yesterday, last 7 days, this month, last month or a custom range).
- Breakdowns by payment method, vehicle type, day and staff member.
- CSV export.

## Technologies Used

### Backend

- **Java 17**
- **Spring Boot**
- **Spring Web**
- **Spring Data JPA**
- **Spring Security** (staff login, roles and CSRF protection)
- **Hibernate**
- **Jakarta Bean Validation**
- **Maven**

### Frontend

- **React** (JavaScript / JSX)
- **Vite**

### Database

- **MySQL**
- **MySQL Workbench**

### Development Tools

- **IntelliJ IDEA**
- **Postman**
- **Git / GitHub**
- UML diagramming tool used for system design

## Software Design

### System Architecture

The system is split into a React frontend (the view) and a Spring Boot REST backend. The backend follows a layered architecture, an MVC-style separation where controllers handle requests, services hold the business rules, and entities hold the data:

```text
React Frontend
      |
      | HTTP / JSON
      v
Controller
      |
      v
Service
      |
      v
Repository
      |
      v
MySQL Database
```

#### Layer Responsibilities

- **Controller** – receives HTTP requests and returns API responses.
- **Service** – contains the business logic of the parking system.
- **Repository** – handles database access through Spring Data JPA.
- **Entity** – represents persistent domain data stored in MySQL.
- **DTO** – represents request and response data exchanged through the API.

### MVC Architecture

The project uses MVC split across two applications: React draws the screens in the browser, and Spring Boot exposes the data and rules as a REST API. They talk only through JSON over HTTP.

| MVC part | In this project | Responsibility |
|---|---|---|
| **Model** | `Entity/` (data), `Service/`, `Strategy/`, `Factory/` (business rules), `Repository/` (storage) | Parking data and every rule: slot assignment, fees, payments, voiding, roles |
| **View** | `frontend/src/pages/`, `components/`, `modals/` | What the attendant and admin see and click; shows data returned by the API |
| **Controller** | `Controller/` (e.g. `ParkingController`, `PaymentController`) | Takes each HTTP request, checks the input (DTO validation), calls the right service and returns JSON |

Example – a vehicle leaves: the **View** (`ExitPanel`) sends `POST /api/payments` → the **Controller** (`PaymentController`) validates the `PaymentRequest` → the **Model** (`PaymentService`) calculates the fee with the fee strategy, saves the `Payment`, completes the `Ticket` and frees the `ParkingSlot` → the controller returns the payment and the View shows the receipt.

### Class Design

#### Domain classes

| Class | Responsibility |
|---|---|
| **ParkingLot** | The facility and its settings: rates, overstay limit, void window |
| **ParkingSlot** | One parking space with its number, type and status |
| **Vehicle** | A vehicle identified by its plate number and type |
| **Ticket** | One parking session: entry/exit time, assigned slot, status, who issued or voided it |
| **Payment** | The payment for one ticket: amount, method, receipt number, who processed it |
| **Staff** | A login account (attendant or admin); the password is stored only as a BCrypt hash |

Relationships:

- A **ParkingLot** has many **ParkingSlots** (one-to-many).
- A **Ticket** belongs to one **Vehicle** and one **ParkingSlot**; a vehicle or slot can have many tickets over time, but only one active ticket at once.
- A **Payment** is for exactly one **Ticket** (one-to-one).
- A **Ticket** records the **Staff** member who issued it and, if voided, who voided it; a **Payment** records who processed it.

```mermaid
classDiagram
    direction LR
    class ParkingLot {
        -Long id
        -String name
        -String location
        -BigDecimal firstHourRate
        -BigDecimal succeedingHourRate
        -Integer overstayAfterHours
        -Integer voidWindowMinutes
    }
    class ParkingSlot {
        -Long id
        -String slotNumber
        -SlotType slotType
        -SlotStatus status
        -boolean active
    }
    class Vehicle {
        -Long id
        -String plateNumber
        -VehicleType vehicleType
    }
    class Ticket {
        -Long id
        -String ticketNumber
        -LocalDateTime entryTime
        -LocalDateTime exitTime
        -TicketStatus status
        -String voidReason
    }
    class Payment {
        -Long id
        -String receiptNumber
        -BigDecimal amount
        -PaymentMethod paymentMethod
        -PaymentStatus status
        -LocalDateTime paymentTime
    }
    class Staff {
        -Long id
        -String username
        -String passwordHash
        -String fullName
        -StaffRole role
        -boolean active
        +isAdmin() boolean
    }
    ParkingLot "1" --> "*" ParkingSlot : has
    Ticket "*" --> "1" Vehicle : for
    Ticket "*" --> "1" ParkingSlot : assigned to
    Payment "1" --> "1" Ticket : pays
    Ticket "*" --> "0..1" Staff : issuedBy / voidedBy
    Payment "*" --> "0..1" Staff : processedBy
```

Enums: `SlotType` (STANDARD, MOTORCYCLE, PWD), `SlotStatus` (AVAILABLE, OCCUPIED, OUT_OF_SERVICE), `VehicleType` (MOTORCYCLE, CAR), `TicketStatus` (ACTIVE, COMPLETED, VOIDED), `PaymentMethod` (CASH, GCASH, CARD), `PaymentStatus` (PENDING, PAID, FAILED, VOIDED) and `StaffRole` (ADMIN, ATTENDANT).

A ticket starts **ACTIVE** when the car enters and ends as either **COMPLETED** (paid and left) or **VOIDED** (cancelled with a reason). Payments are currently always recorded as **PAID** at the exit booth; PENDING, FAILED and VOIDED are reserved for a future online GCash or card gateway, where a payment can wait for confirmation or be declined.

#### Service and design pattern classes

```mermaid
classDiagram
    class PaymentService {
        +processPayment(ticketNumber, method, staff) Payment
        +calculateFee(ticket, endTime, lot) BigDecimal
    }
    class FeeCalculationStrategy {
        <<interface>>
        +calculateFee(entryTime, exitTime, lot) BigDecimal
    }
    class HourlyFeeStrategy {
        +calculateFee(entryTime, exitTime, lot) BigDecimal
    }
    class PaymentProcessorFactory {
        +getProcessor(method) PaymentProcessor
    }
    class PaymentProcessor {
        <<abstract>>
        +getMethod() PaymentMethod
        #getReceiptCode() String
        +generateReceiptNumber() String
    }
    class CashPaymentProcessor
    class GCashPaymentProcessor
    class CardPaymentProcessor
    class ParkingService {
        +enterVehicle(plate, vehicleType, slotType, slotNumber, staff) Ticket
    }
    class VehicleService
    class ParkingSlotService
    class TicketService

    PaymentService --> FeeCalculationStrategy : uses
    FeeCalculationStrategy <|.. HourlyFeeStrategy
    PaymentService --> PaymentProcessorFactory : uses
    PaymentProcessorFactory --> PaymentProcessor : creates
    PaymentProcessor <|-- CashPaymentProcessor
    PaymentProcessor <|-- GCashPaymentProcessor
    PaymentProcessor <|-- CardPaymentProcessor
    ParkingService --> VehicleService
    ParkingService --> ParkingSlotService
    ParkingService --> TicketService
    PaymentService --> ParkingSlotService
```

### Design Patterns

| Pattern | Where | What it does |
|---|---|---|
| **Strategy** | `Strategy/FeeCalculationStrategy`, `Strategy/HourlyFeeStrategy` | The pricing rule is its own class behind an interface. `PaymentService` only calls `FeeCalculationStrategy`, so a new rule (flat rate, daily maximum, rates per vehicle type) can be added as a new class without touching the payment code. |
| **Factory** | `Factory/PaymentProcessorFactory`, `Factory/PaymentProcessor` and its `Cash`, `GCash` and `Card` subclasses | Returns the processor for the chosen payment method, so `PaymentService` has no `if`/`switch` on the method. Each processor creates a receipt number that shows how the fee was paid (`RCT-CSH-…`, `RCT-GCS-…`, `RCT-CRD-…`). |
| **Repository** | `Repository/` | Spring Data JPA interfaces hide all SQL from the services. |
| **Facade** | `ParkingService.enterVehicle` | One call that coordinates the vehicle, slot and ticket services for a vehicle entry. |
| **DTO (Data Transfer Object)** | `DTO/` | Request and response objects carry only the fields the API needs, with validation rules. |
| **Dependency Injection** | All services, controllers and components | Spring creates each object and passes in what it needs through the constructor, so classes depend on interfaces and are easy to test. |
| **Chain of Responsibility** | `Config/SecurityConfig`, `Config/StaffSessionFilter` | Each request passes through a chain of security filters (session check, CSRF, role check) before it reaches a controller. |
| **Singleton** | Spring beans | Each service, repository and component exists once and is shared by the whole application. |

On the frontend, **custom React hooks** (`useParkingData`, `useToasts`, `useHashRoute`, `useNow`) keep data loading and state apart from the page components.

### Object-Oriented Principles Applied

- **Encapsulation** – entity fields are private and changed only through methods; the password is stored only as a BCrypt hash and never sent to the frontend (`@JsonIgnore`).
- **Abstraction** – services call interfaces (`FeeCalculationStrategy`, the repositories) without knowing how they work inside.
- **Inheritance** – `CashPaymentProcessor`, `GCashPaymentProcessor` and `CardPaymentProcessor` extend `PaymentProcessor`; every custom exception extends `ParkingException`, which carries its HTTP status.
- **Polymorphism** – `PaymentService` calls `generateReceiptNumber()` on whichever processor the factory returns, and the global exception handler treats every `ParkingException` the same way while each subclass reports its own status.
- **Single Responsibility** – each class has one job: controllers handle HTTP, services handle rules, repositories handle storage, the strategy handles pricing.
- **Open/Closed** – new pricing rules and payment methods are added as new classes instead of by editing existing ones.

## Project Structure

A simplified project structure is shown below:

```text
smart-parking/
|
|-- backend/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/
|   |   |   |   `-- com/parking/management/
|   |   |   |       |-- Config/        (security, login sessions, first admin account)
|   |   |   |       |-- Controller/
|   |   |   |       |-- DTO/
|   |   |   |       |-- Entity/
|   |   |   |       |-- Enums/
|   |   |   |       |-- Exceptions/    (custom exceptions and global error handler)
|   |   |   |       |-- Factory/       (Factory pattern: payment processors)
|   |   |   |       |-- Repository/
|   |   |   |       |-- Service/
|   |   |   |       |-- Strategy/      (Strategy pattern: fee calculation)
|   |   |   |       `-- ParkingManagementApplication.java
|   |   |   `-- resources/
|   |   |       `-- application.properties
|   |   `-- test/          (unit tests for the fee strategy and payment factory)
|   |-- .env               (local only, not committed - see setup step 3)
|   |-- pom.xml
|   |-- mvnw
|   `-- mvnw.cmd
|
|-- frontend/
|   |-- src/
|   |   |-- assets/
|   |   |-- components/
|   |   |-- hooks/
|   |   |-- modals/
|   |   |-- pages/
|   |   |-- api.js
|   |   |-- App.jsx
|   |   |-- main.jsx
|   |   |-- styles.css
|   |   `-- utils.js
|   |-- package.json
|   `-- vite.config.js
|
|-- docs/
|   |-- reports/           (weekly progress reports)
|   |-- screenshots/       (screenshots used in this README)
|   `-- uml/
|       |-- use-case-diagram.png
|       |-- class-diagram.png
|       |-- sequence-diagram.png
|       `-- activity-diagram.png
|
|-- start.bat              (Windows: starts backend and frontend together)
`-- README.md
```

> **Note:** The exact folder structure may change as development continues. The repository should still keep the source code, documentation, UML files, configuration files, and README organized.

## Setup / Execution Instructions

### Prerequisites

Before running the project, install:

- Java 17
- IntelliJ IDEA or another Java IDE
- Maven, or use the included Maven Wrapper (`mvnw` / `mvnw.cmd`)
- MySQL Server
- MySQL Workbench
- Node.js and npm
- Postman (optional, for API testing)

You can also open the project in VS Code; `.vscode/launch.json` runs the backend with `backend/.env` loaded.

### 1. Clone the Repository

```bash
git clone https://github.com/surigaoadrian/smart-parking.git
cd smart-parking
```

### 2. Create the MySQL Database

Make sure the MySQL server is running, then open MySQL Workbench and execute:

```sql
CREATE DATABASE parking_management;
```

The tables are created automatically the first time the backend starts.

### 3. Create the `backend/.env` File

The backend reads the database password and the first admin account from environment variables. Create a file named `.env` inside the `backend/` folder:

```properties
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
ADMIN_USERNAME=admin
ADMIN_PASSWORD=choose_a_strong_password
```

- `DB_USERNAME` / `DB_PASSWORD` – your local MySQL login.
- `ADMIN_USERNAME` / `ADMIN_PASSWORD` – the first admin account. It is created only when the staff table is empty (the first run on a new database). Change the password after the first login.

`.env` is listed in `.gitignore`. Never commit it.

Optional settings (defaults shown):

| Variable | Default | Meaning |
|---|---|---|
| `SESSION_MAX_LIFETIME` | `8h` | How long a login lasts |
| `APP_TIME_ZONE` | `Asia/Manila` | Time zone used for entry/exit times, fees and "today" in reports |

> **Note:** Spring Boot does not read `.env` files by itself. `start.bat` and the VS Code launch configuration (`.vscode/launch.json`) load it for you. If you run the backend any other way (for example from IntelliJ), set these variables in the run configuration.

### 4. Run the System

#### Option A: `start.bat` (Windows, recommended)

Double-click `start.bat` in the project root. It:

1. Loads `backend/.env`.
2. Starts the backend in a window named **Smart Parking - Backend** (http://localhost:8080).
3. Starts the frontend in a window named **Smart Parking - Frontend** (http://localhost:5173), running `npm install` first if needed.
4. Opens http://localhost:5173 in the browser.

The first backend start can take longer while Maven downloads dependencies. If the page shows "Request failed (502)", the backend is not up yet: wait for the backend window to show `Started ParkingManagementApplication`, then refresh. Close both windows to stop the system.

#### Option B: Run each part manually

Backend (with the `.env` variables set in the terminal):

```bash
cd backend
./mvnw spring-boot:run       # macOS / Linux
mvnw.cmd spring-boot:run     # Windows
```

Frontend, in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The backend runs at http://localhost:8080 and the frontend at http://localhost:5173. The Vite dev server forwards `/api` requests to the backend, so no CORS setup is needed.

### 5. First Login and Lot Setup

1. Open http://localhost:5173 and choose **Administrator? Use the admin sign in**.
2. Sign in with the `ADMIN_USERNAME` and `ADMIN_PASSWORD` from `backend/.env`, then change the password.
3. Open **Settings** and enter the first-hour rate, succeeding-hour rate, overstay limit and slot rows. The first save creates the parking lot.
4. Open **Staff** to create attendant accounts.

Attendants sign in on the normal staff sign-in page.

### 6. Testing the API with Postman

All endpoints except login require a signed-in session, and requests that change data need a CSRF token:

1. `GET /api/auth/csrf` – sets the `XSRF-TOKEN` cookie.
2. `POST /api/auth/login` with the username and password, sending the cookie value in the `X-XSRF-TOKEN` header.
3. Send the following requests with the same cookies and the `X-XSRF-TOKEN` header.

Example vehicle entry request:

```http
POST /api/parking/entry
```

```json
{
  "plateNumber": "ABC 1234",
  "vehicleType": "CAR",
  "slotType": "STANDARD"
}
```

The backend assigns an available slot, marks the slot as occupied, and creates an active parking ticket.

### Main API Endpoints

| Area | Endpoints | Access |
|---|---|---|
| Login | `GET /api/auth/csrf`, `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/password` | Login is public; the rest need a session |
| Vehicle entry | `POST /api/parking/entry` | Staff |
| Tickets | `GET /api/tickets/active`, `GET /api/tickets/{ticketNumber}`, `POST /api/tickets/{ticketNumber}/void`, `GET /api/tickets/voided/today` | Staff |
| Payments | `GET /api/payments`, `POST /api/payments` | Staff |
| Slots | `GET /api/slots`, `GET /api/slots/available` | Staff |
| Parking lot | `GET /api/parking-lots`, `GET /api/parking-lots/{id}` | Staff |
| Lot settings | `POST /api/parking-lots`, `PUT /api/parking-lots/{id}`, `PUT /api/parking-lots/{id}/slots` | Admin |
| Staff accounts | `GET/POST /api/staff`, `PATCH/DELETE /api/staff/{id}`, `POST /api/staff/{id}/reset-password` | Admin |
| Reports | `GET /api/reports` | Admin |

## UML Diagrams

The project includes the required UML design artifacts. The diagram files should be stored inside:

```text
docs/uml/
```

### Use Case Diagram

The Use Case Diagram identifies the major actors and the primary functions of the Smart Parking system, including parking entry, slot assignment, duration tracking, fee calculation, payment, and vehicle exit.

![Use Case Diagram](docs/uml/use-case-diagram.png)

### Class Diagram

The Class Diagram represents the core object-oriented design of the system, including the relationships among `ParkingLot`, `ParkingSlot`, `Vehicle`, `Ticket`, and `Payment`. This is the original design; the current classes, including `Staff` and the design pattern classes, are shown in [Class Design](#class-design).

![Class Diagram](docs/uml/class-diagram.png)

### Sequence Diagram

The Sequence Diagram illustrates the interactions among the driver, parking attendant, system, parking lot, and cashier during vehicle entry, parking slot assignment, fee calculation, payment, and exit processing.

![Sequence Diagram](docs/uml/sequence-diagram.png)

### Activity Diagram

The Activity Diagram illustrates the complete parking workflow from vehicle entry to vehicle exit. It includes alternate paths for unavailable parking slots and declined payments.

![Activity Diagram](docs/uml/activity-diagram.png)

## Screenshots

> Screenshots are stored in `docs/screenshots/`.

| Screen | Screenshot |
|---|---|
| Login | ![Login](docs/screenshots/login.png) |
| Live lot view (dashboard) | ![Live lot view](docs/screenshots/live-lot.png) |
| Vehicle entry and printed ticket | ![Vehicle entry and printed ticket](docs/screenshots/vehicle-entry-printed-ticket.png) |
| Exit and payment receipt | ![Exit and payment receipt](docs/screenshots/exit-payment.png) |
| Active sessions | ![Active sessions](docs/screenshots/active-sessions.png) |
| Settings (lot layout and rates) | ![Settings](docs/screenshots/lot-layout-rates.png) |
| Staff accounts (admin) | ![Staff](docs/screenshots/staff.png) |
| Reports (admin) | ![Reports](docs/screenshots/reports.png) |

## Running the Tests

```bash
cd backend
./mvnw test
```

- `HourlyFeeStrategyTest` – first-hour minimum, partial hours, longer stays and missing rates.
- `PaymentProcessorFactoryTest` – the right processor for each method, receipt number format, unsupported methods.
- `ParkingManagementApplicationTests` – the application starts (needs MySQL running and `backend/.env` set).

## Current Development Status

The system works end to end: staff sign in, register vehicle entry, monitor active sessions, take payment and release the slot on exit.

Completed so far:

- Spring Boot backend with a layered architecture (Controller, Service, Repository) on MySQL.
- React (JavaScript) + Vite frontend for the live lot view, entry, exit and payment, active sessions, payments, settings, staff and reports.
- Staff login with attendant and admin roles, session limits and CSRF protection (Spring Security).
- Staff account management and admin reports with CSV export.
- Ticket voiding with a reason and a void window.
- Printable ticket and receipt.
- First-time setup from the Settings page on a new database.
- Database row locks so two consoles cannot assign the same slot, enter the same plate twice, or both pay and void one ticket.
- Server-side input validation and a global exception handler with clear error messages.
- All times use Philippine time (`Asia/Manila`), whatever the server's time zone.
- Strategy pattern for fee calculation and Factory pattern for payment methods, with unit tests.
- UML design artifacts prepared.

Progress reports are in `docs/reports/`.

## Known Limitations

- GCash and card payments are only recorded; the system does not connect to a real payment gateway.
- No lost-ticket handling yet; a lost ticket has to be found by plate number and voided or paid manually.
- One pricing rule for all vehicles (first hour + succeeding hours); no grace period or daily maximum.
- Some API responses return JPA entities directly instead of response DTOs.
- No limit on repeated failed login attempts.
- Runs on a single server with a local MySQL database; it has not been deployed online.
- Automated tests cover the fee strategy and payment factory only.

## Future Improvements

- More automated tests for slot locking, login rules, the void window and reports.
- Lost-ticket handling: find the session by plate and charge a lost-ticket fee set in Settings.
- Pricing rules: a grace period, a daily maximum fee and rates per vehicle type.
- Record the cash amount received and change, and a reference number for GCash and card payments.
- Limit repeated failed login attempts.
- Response DTOs so the API no longer returns JPA entities directly.
- Update the UML diagrams to include staff accounts, voiding and reports.

## Academic Purpose

This project is developed as an academic capstone requirement to demonstrate object-oriented analysis, UML modeling, software architecture, and implementation using an OOP-capable technology stack.

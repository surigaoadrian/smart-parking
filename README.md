# Parking Management System (Smart Parking)

## Project Description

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

## Technology Stack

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

## System Architecture

The backend follows a layered architecture:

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

### Layer Responsibilities

- **Controller** – receives HTTP requests and returns API responses.
- **Service** – contains the business logic of the parking system.
- **Repository** – handles database access through Spring Data JPA.
- **Entity** – represents persistent domain data stored in MySQL.
- **DTO** – represents request and response data exchanged through the API.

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
|   |   |   |       |-- Repository/
|   |   |   |       |-- Service/
|   |   |   |       `-- ParkingManagementApplication.java
|   |   |   `-- resources/
|   |   |       `-- application.properties
|   |   `-- test/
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

## Core Domain Classes

The current system design is centered around the following major domain concepts:

- **ParkingLot** – represents the parking facility and its parking configuration.
- **ParkingSlot** – represents an individual parking space and its current status/type.
- **Vehicle** – stores vehicle information such as plate number and vehicle type.
- **Ticket** – represents a parking session, including entry time, exit time, assigned slot, and ticket status.
- **Payment** – represents payment information associated with a parking ticket.
- **Staff** – a staff login account (username, hashed password, full name, active flag) with a role of attendant or admin. Tickets record the staff member who issued them, and payments record who processed them.

Supporting enums are used for values such as slot status, slot type, vehicle type, ticket status, payment method, payment status, and staff role.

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

The Class Diagram represents the core object-oriented design of the system, including the relationships among `ParkingLot`, `ParkingSlot`, `Vehicle`, `Ticket`, and `Payment`.

![Class Diagram](docs/uml/class-diagram.png)

### Sequence Diagram

The Sequence Diagram illustrates the interactions among the driver, parking attendant, system, parking lot, and cashier during vehicle entry, parking slot assignment, fee calculation, payment, and exit processing.

![Sequence Diagram](docs/uml/sequence-diagram.png)

### Activity Diagram

The Activity Diagram illustrates the complete parking workflow from vehicle entry to vehicle exit. It includes alternate paths for unavailable parking slots and declined payments.

![Activity Diagram](docs/uml/activity-diagram.png)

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
- UML design artifacts prepared.

Progress reports are in `docs/reports/`.

## Planned Improvements

- Automated tests for fee calculation, slot locking, login rules, the void window and reports.
- Lost-ticket handling: find the session by plate and charge a lost-ticket fee set in Settings.
- Pricing rules: a grace period, a daily maximum fee and rates per vehicle type.
- Record the cash amount received and change, and a reference number for GCash and card payments.
- Limit repeated failed login attempts.
- Response DTOs so the API no longer returns JPA entities directly.
- Update the UML diagrams to include staff accounts, voiding and reports.

## Contributors

Add the project members here if applicable.

```text
Name - Role
```

## Academic Purpose

This project is developed as an academic capstone requirement to demonstrate object-oriented analysis, UML modeling, software architecture, and implementation using an OOP-capable technology stack.

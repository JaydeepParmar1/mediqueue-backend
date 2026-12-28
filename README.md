# MediQueue Backend

REST API for **MediQueue**, a hospital queue, appointment booking, billing, and consultation management system built with Spring Boot and PostgreSQL. It pairs dynamic schedule-based slot generation with a real-time priority queue engine designed for a single-clinic reception desk, doctors, patients, and admins.

## Features

- **Role-Based JWT Authentication:** Stateless JWT authentication with Spring Security (`@PreAuthorize`) supporting `PATIENT`, `RECEPTIONIST`, `DOCTOR`, and `ADMIN` roles. Logout blacklists tokens in a `revoked_tokens` table to block reuse.
- **On-the-Fly Slot Generation:** Instead of pre-storing static slot rows in PostgreSQL, `DoctorSchedule` stores one weekly rule per working day (`dayOfWeek`, `startTime`, `endTime`, `slotMinutes`). Available slots are calculated in memory when queried and cross-checked against non-`CANCELLED` appointments.
- **Server-Side Booking Cutoff:** Past dates, elapsed slots for the current day, and any slot less than 1 hour from `LocalDateTime.now()` are marked unavailable in `DoctorService.getAvailableSlots()` and rejected in `AppointmentService.bookAppointment()`.
- **Priority Queue Engine:** Separates active patients into **Now Serving** (`IN_CONSULTATION`), a **Waiting Room** (capped at 4 patients), and **Lobby** overflow across three appointment types:
  - Priority `1` — `EMERGENCY` (walk-in, `slotTime = null`, `effectiveTime = now`)
  - Priority `2` — `BOOKED` (scheduled slot, `effectiveTime = appointmentDate + slotTime`)
  - Priority `3` — `WALK_IN` (regular walk-in, `slotTime = null`, `effectiveTime = now`)
- **Automated Workflows:**
  - Booking an appointment or registering a walk-in automatically creates a `PENDING` `Payment` record using the doctor's consultation fee.
  - Saving a prescription for an `IN_CONSULTATION` appointment immediately transitions it to `COMPLETED`, records `completedAt`, and calls `queueEngineService.promoteWaitingRoom(...)` to refill the waiting room from the lobby. Editing an existing prescription on an already-`COMPLETED` appointment leaves its status and timestamp untouched.
  - Cancelling a booked or waiting appointment frees the slot dynamically and refills the waiting room (blocked if `IN_CONSULTATION` or `COMPLETED`).

## Tech Stack

- **Language & Framework:** Java, Spring Boot
- **Security:** Spring Security, stateless JWT, role-based authorization (`@PreAuthorize`), token revocation table
- **Persistence:** Spring Data JPA, Hibernate, PostgreSQL
- **Build Tool:** Maven

## Domain Model

### Entities

| Entity | Purpose |
| :--- | :--- |
| `User` | Stores login credentials, contact info, and `Role` across patients, doctors, receptionists, and admins. |
| `RevokedToken` | Stores logged-out JWTs so they cannot be reused after `/api/auth/logout`. |
| `Doctor` | Doctor profile linked to a `User`, consultation fee, experience, room number, and specializations. |
| `Specialization` | Medical department or specialty assigned to doctors. |
| `DoctorSchedule` | Weekly recurring schedule rule (`dayOfWeek`, `startTime`, `endTime`, `slotMinutes`) per doctor. |
| `Appointment` | Holds scheduled bookings, walk-ins, and emergencies along with token number, priority rank, `effectiveTime`, and queue status. |
| `Payment` | Tracks consultation fee, `PaymentStatus`, and `PaymentMethod` per appointment. |
| `Prescription` | Stores diagnosis, medicines, notes, and follow-up date linked to an appointment. |

### Enums

- **`Role`:** `PATIENT`, `RECEPTIONIST`, `DOCTOR`, `ADMIN`
- **`AppointmentType`:** `BOOKED`, `WALK_IN`, `EMERGENCY`
- **`AppointmentStatus`:** `BOOKED`, `CHECKED_IN`, `IN_CONSULTATION`, `COMPLETED`, `CANCELLED`
- **`PaymentStatus`:** `PENDING`, `PAID`
- **`PaymentMethod`:** `CASH`, `UPI`, `CARD`

## How Scheduling & Queue Priority Work

1. **Dynamic Slots vs. Static Rows:** Storing one `DoctorSchedule` row per weekday avoids generating thousands of pre-populated slot rows per year. Updating `slotMinutes` from `15` to `30` immediately reshapes the generated slots on the next request.
2. **Sequential Tokens Without Renumbering:** Each appointment receives a daily sequential `tokenNumber` (`countByDoctorIdAndAppointmentDate + 1`). When an emergency arrives, existing token numbers and active consultations stay untouched; ordering is resolved using `priorityRank` ascending followed by `effectiveTime` ascending.
3. **1-Hour Lead-Time Rule:** `slotDateTime.isBefore(LocalDateTime.now().plusHours(1))` handles past dates, earlier times today, and near-term slots in a single check on both slot listing and booking.

## Confirmed API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/logout` | Authenticated | Inserts the active JWT into `revoked_tokens`. |
| `GET` | `/api/specializations` | Authenticated | Lists all specializations. |
| `POST` | `/api/specializations` | `ADMIN` | Creates a new specialization. |
| `GET` | `/api/doctors` | Public | Lists doctors (supports optional `?specialization=` query param). |
| `GET` | `/api/doctors/{id}` | Public | Returns a single doctor profile. |
| `POST` | `/api/doctors` | `ADMIN` | Creates a doctor account and profile. |
| `POST` | `/api/doctors/{id}/schedules` | `ADMIN` | Saves or updates a doctor's weekly schedule (`200 OK`, empty body). |
| `GET` | `/api/doctors/{id}/slots?date=YYYY-MM-DD` | Public | Generates available slots on the fly with the 1-hour cutoff applied. |
| `POST` | `/api/appointments` | `PATIENT` | Books an available slot and creates a `PENDING` payment. |
| `GET` | `/api/queue/doctor/{id}/today` | Public | Returns today's read-only queue board (`nowServing`, `waitingRoom`, `lobby`) for live displays. |

Additional backend workflows are implemented in `AppointmentService` (`checkIn`, `registerWalkIn`, `cancel`, `getMyAppointments`), `QueueEngineService` (waiting-room promotion and calling next), `PrescriptionService` (`savePrescription`, `getByAppointmentId`), and payment tracking.

## Package Structure

```text
src/main/java/com/mediqueue/mediqueue_backend/
├── controller/     # REST controllers (e.g., DoctorController)
├── dto/            # Request and response DTOs
├── entity/         # JPA entities
│   └── enums/      # Status, type, payment, and role enums
├── repository/     # Spring Data JPA repositories
└── service/        # AppointmentService, DoctorService, PrescriptionService, QueueEngineService
```

## Getting Started

### Prerequisites

- Java (JDK matching the version in `pom.xml`)
- Maven (or use the bundled Maven Wrapper)
- PostgreSQL running locally

### 1. Clone the Repository

```bash
git clone [https://github.com/JaydeepParmar1/mediqueue-backend.git](https://github.com/JaydeepParmar1/mediqueue-backend.git)
cd mediqueue-backend
```

### 2. Configure PostgreSQL & Application Properties

Create a local PostgreSQL database named `mediqueue`, then configure `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mediqueue
spring.datasource.username=postgres
spring.datasource.password=your_local_password
spring.jpa.hibernate.ddl-auto=update
```

Configure any JWT secret and expiration properties required by your local setup via `application.properties` or environment variables, and avoid committing real secrets to version control.

### 3. Run the Application

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

## Frontend Integration

CORS in `SecurityConfig` is configured to allow `http://localhost:5173` (the MediQueue Vue 3 frontend). Update `setAllowedOrigins(...)` before deploying to another domain or port.

## Planned Improvements

- **`DoctorLeave` entity:** Support specific holidays, sick days, and half-day overrides on top of recurring weekly schedules.
- **Structured `PrescriptionItem` table:** Split medicine name, dosage, and duration into separate child rows.
- **Priority aging:** Promote long-waiting walk-in patients to prevent starvation during emergency spikes.
- **Reception lookup & admin analytics:** Add a today's-appointments listing endpoint for check-in (removing the need to paste Appointment IDs) and dashboard summary metrics.
- **Security hardening:** Strip contact fields (`email`, `phone`) from public doctor responses and enforce ownership checks on patient cancel, payment, and prescription lookups.

## Author

**Jaydeep Parmar** — [GitHub](https://github.com/JaydeepParmar1)

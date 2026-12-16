# 🏥 Telemedicine Platform – Full-Stack Healthcare Management System

A modern **Full-Stack Telemedicine Platform** designed to connect patients, doctors, and administrators through a secure and interactive healthcare environment.

Built with **Angular, Spring Boot, PostgreSQL, and WebRTC**, this platform provides a complete digital healthcare experience, including appointment scheduling, online video consultations, patient management, medical reports, prescription management, and role-based administration.

The project focuses on modern web architecture, secure API development, real-time communication, and efficient healthcare workflow management.

## 🎯 Project Overview

The platform aims to simplify access to healthcare services by providing a centralized digital environment where patients can connect with doctors, schedule appointments, and attend remote consultations.

It also provides dedicated dashboards for doctors and administrators, allowing them to manage their activities, monitor appointments, handle medical documentation, and oversee platform operations.

## ✨ Key Features

### 🔐 1. Authentication & Security
- Secure registration and login.
- JWT-based authentication.
- Access and refresh token management.
- Role-based access control (RBAC).
- CAPTCHA verification during login.
- BCrypt password hashing.
- Rate limiting for authentication endpoints.
- Protected API endpoints and Angular routes.
- Administrative activity audit logging.

### 👤 2. Patient Dashboard
- Browse the directory of verified doctors.
- View doctor profiles and medical specialties.
- Explore available appointment slots.
- Book medical appointments.
- View upcoming and previous appointments.
- Reschedule or cancel active appointments.
- Access validated medical prescriptions.
- Download prescriptions in PDF format.
- Receive appointment notifications.

### 👨‍⚕️ 3. Doctor Dashboard
- Manage professional profiles.
- Configure weekly availability schedules.
- Manage exceptional unavailability periods.
- View and manage appointments.
- Reschedule future appointments.
- Access authorized patient medical records.
- Write and manage medical consultation reports.
- Record observations and diagnoses.
- Create, edit, and validate medical prescriptions.
- Access prescription revision history.
- Receive notifications and appointment reminders.

### 🛡️ 4. Admin Dashboard
- Monitor platform statistics.
- Manage patient and doctor accounts.
- Review pending doctor registration requests.
- Approve or reject doctor applications.
- Verify professional doctor accounts.
- Activate or suspend user accounts.
- Manage appointments.
- Access administrative audit logs.

### 📅 5. Appointment Management System
- Dynamic doctor availability management.
- Weekly appointment scheduling.
- Configurable appointment slot duration.
- Automatic filtering of unavailable slots.
- Prevention of overlapping appointments.
- Protection against concurrent double bookings.
- Transactional appointment management.
- Automatic notifications and appointment reminders.

The booking system uses PostgreSQL constraints and transaction management to ensure scheduling consistency.

### 🎥 6. Real-Time Video Teleconsultation

One of the main features of this platform is its integrated video consultation system.

- Real-time audio and video communication.
- WebRTC peer-to-peer communication.
- Secure room access based on appointment authorization.
- Real-time signaling using WebSocket and STOMP.
- Temporary in-session chat.
- Screen-sharing functionality.
- Camera and microphone controls.
- Call termination functionality.

Only the patient and doctor associated with an eligible appointment can access its consultation room.

Audio and video streams are exchanged peer-to-peer and are not received or stored by the application server.

### 📄 7. Medical Reports & Prescription Management
- Digital consultation reports.
- Medical observations and diagnoses.
- Prescription creation and editing.
- Draft and validation workflows.
- Prescription revision history.
- PDF prescription generation.
- SHA-256 content hashing.
- HMAC-SHA256 integrity verification.

Validated prescriptions include an internal integrity proof linked to the appointment, doctor, prescription, and validation timestamp.

### 🤖 8. AI-Assisted Prescription Drafting
- Generate prescription drafts from consultation notes using an LLM API.
- Server-side AI integration.
- Medical note anonymization before external API requests.
- Editable generated drafts.
- Prescription revision tracking.
- Doctor review and validation before publication.

AI-generated content remains a draft and requires professional medical verification. It is not automatically approved or made visible to patients.

## 🛠️ Technologies & Tools

| Technology | Purpose |
|---|---|
| Angular | Frontend framework |
| TypeScript | Frontend programming language |
| Angular Material | UI components |
| Tailwind CSS | Responsive interface styling |
| Java 21 | Backend programming language |
| Spring Boot | Backend application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database access |
| PostgreSQL | Relational database |
| Flyway | Database versioning and migrations |
| MapStruct | DTO mapping |
| JWT | Secure authentication |
| BCrypt | Password hashing |
| WebRTC | Real-time audio and video |
| WebSocket / STOMP | Real-time communication and signaling |
| Maven | Backend dependency management |
| npm | Frontend dependency management |
| Docker Compose | Database containerization |
| Git & GitHub | Version control |

## 🏗️ System Architecture

The project follows a layered backend architecture combined with an Angular standalone frontend.

### Backend Architecture

The Spring Boot backend separates responsibilities into:

- **Controllers:** Handle HTTP requests and API endpoints.
- **Services:** Implement business logic and application workflows.
- **Repositories:** Manage database operations.
- **DTOs:** Define data transfer between frontend and backend.
- **Mappers:** Convert entities and DTOs using MapStruct.
- **Security:** Handle JWT authentication and role-based authorization.
- **Migrations:** Manage database schema changes using Flyway.

The API uses DTOs and mappers to avoid exposing JPA entities directly.

### Frontend Architecture

The Angular application provides:

- Standalone Angular components.
- Role-based navigation and protected routes.
- Authentication and token management.
- Dedicated dashboards for each user role.
- Angular Material components.
- Tailwind CSS styling.
- API integration with the Spring Boot backend.

### High-Level Architecture

```text
                 ANGULAR FRONTEND
              Angular + Material
                + Tailwind CSS
                       |
                       | REST API / JWT
                       |
               SPRING BOOT BACKEND
                       |
          +------------+-------------+
          |            |             |
      Security     Controllers    Services
          |            |             |
          +------------+-------------+
                       |
                  Repositories
                       |
                  PostgreSQL
                       |
                    Flyway

          REAL-TIME COMMUNICATION
                       |
              WebSocket / STOMP
                       |
                    WebRTC
                       |
              Doctor ↔ Patient

          EXTERNAL INTEGRATIONS
                       |
                SMTP / LLM API
```

## 📂 Project Structure

```text
Telemedicine-Platform/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── .../
│   │   │   │       ├── controllers/
│   │   │   │       ├── services/
│   │   │   │       ├── repositories/
│   │   │   │       ├── dto/
│   │   │   │       ├── mappers/
│   │   │   │       └── security/
│   │   │   │
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   │
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   └── app/
│   │       ├── components/
│   │       ├── services/
│   │       ├── guards/
│   │       └── ...
│   └── package.json
│
├── docker-compose.yml
├── .env.example
└── README.md
```

## ⚙️ Installation & Setup

### Prerequisites

Make sure you have installed:

- Node.js 22.12+ or 24 LTS.
- npm.
- Java 21.
- Maven 3.9+.
- PostgreSQL 16+ or Docker.

### 1. Clone the repository

```bash
git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
cd YOUR-REPOSITORY
```

### 2. Configure environment variables

Create your local environment file:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Generate secure secrets:

```powershell
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

Generate separate values for:

- `DB_PASSWORD`
- `JWT_SECRET`
- `PRESCRIPTION_SIGNING_SECRET`
- `BOOTSTRAP_ADMIN_PASSWORD`

Add the generated values to your `.env` file.

Never commit `.env` or expose production credentials.

### 3. Start PostgreSQL

Using Docker Compose:

```bash
docker compose up -d db
```

Alternatively, configure a local PostgreSQL instance.

### 4. Configure the backend environment

Load environment variables in PowerShell:

```powershell
Get-Content .env | Where-Object {
    $_ -match '^[A-Za-z_][A-Za-z0-9_]*='
} | ForEach-Object {
    $name, $value = $_ -split '=', 2
    [Environment]::SetEnvironmentVariable($name, $value, 'Process')
}
```

Activate the development profile and start Spring Boot:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
cd backend
mvn spring-boot:run
```

The backend API will be available at:

`http://localhost:8080`

### 5. Start the Angular frontend

Open another terminal:

```bash
cd frontend
npm install
npm start
```

The frontend will be available at:

`http://localhost:4200`

### 6. Initial administrator setup

Configure the following environment variables when creating the first administrator:

- `BOOTSTRAP_ADMIN_EMAIL`
- `BOOTSTRAP_ADMIN_PASSWORD`

The initial administrator is created during application startup if no administrator already exists.

## 🔌 API & Access Control

The REST API is organized around three main user roles:

| API Namespace | Authorized Role |
|---|---|
| `/api/v1/patient/**` | PATIENT |
| `/api/v1/doctor/**` | DOCTOR |
| `/api/v1/admin/**` | ADMIN |

Authentication endpoints include:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/register/doctor`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`

Other API modules cover:

- Doctor availability and appointments.
- Patient appointment booking.
- Medical reports and prescriptions.
- Administrative account management.
- Notifications and audit logs.
- Teleconsultation authorization.

All protected API requests require a valid access token.

## 🧪 Testing

### Backend Tests

```bash
cd backend
mvn test
```

### Frontend Tests

```bash
cd frontend
npm test -- --watch=false
```

Testing covers the backend and frontend application components.

## 🔒 Security & Data Protection

Security is an important part of the platform's architecture.

Implemented mechanisms include:

- JWT-based authentication.
- Role-based authorization.
- BCrypt password hashing.
- Login CAPTCHA verification.
- Authentication rate limiting.
- Refresh token rotation and revocation.
- Protected teleconsultation access.
- Secure appointment authorization.
- Prescription integrity verification.
- Administrative audit logging.

**Healthcare data protection notice:**

Medical records and prescription content are sensitive health information. This project is a development foundation and is not yet certified or ready for production clinical use.

Application-level encryption at rest, regulatory auditing, consent management, retention policies, and the necessary compliance measures under Tunisian Law No. 2004-63 and applicable INPDP requirements must be implemented and verified before real clinical deployment.

## 🔮 Future Improvements

Potential improvements include:

- End-to-end encryption and enhanced protection of medical records.
- Complete healthcare regulatory compliance.
- Advanced doctor and patient analytics.
- Medical document management.
- Improved mobile responsiveness.
- Enhanced notification management.
- Production-ready TURN infrastructure.
- Expanded automated testing.
- Advanced monitoring and deployment infrastructure.

## ⚠️ Disclaimer

This project is developed for educational and software engineering purposes.

It does not provide medical diagnoses or replace professional healthcare services. It must not be used for real clinical operations without the necessary security, privacy, regulatory, and operational safeguards.

## 👩‍💻 Author

**Developed as a Full-Stack Web Development Project.**

Technologies: Angular | Spring Boot | PostgreSQL | WebRTC | Java | TypeScript


# TithiTrack

**Never miss a date. Never miss a renewal.**

TithiTrack is a full-stack Document Expiry and Renewal Management System built with **Java 21 + Spring Boot 3**, **PostgreSQL + Flyway**, and **React + Vite**.

## Key Features

- **JWT Authentication**: Secure registration, login, BCrypt password hashing, and user-scoped data isolation.
- **Dynamic Dashboard**: Real-time counts for Total, Active, Expiring Soon (within 30 days), and Expired documents, plus Upcoming Expirations, Recent Documents, and Expired Documents.
- **Document Management**: Create, view, edit, delete, search, filter by category/status, sort, paginate, and renew documents without creating duplicates.
- **Automated Email Reminders**: Daily Spring Scheduler (`09:00 AM Asia/Kolkata`) sending HTML reminders at **30, 7, and 1 day** before expiry, with duplicate prevention (`(document_id, days_before, expiry_date)`) and retry support for failed deliveries.
- **Dual Email Provider**: Supports **Gmail SMTP** (local development) and **Resend HTTPS API** (cloud/Render production).
- **OpenAPI / Swagger UI**: Interactive API documentation at `/swagger-ui.html`.

---

## Local Setup

### 1. Database (PostgreSQL)
Create a local PostgreSQL database named `tithitrack` (Flyway will automatically create all tables on startup):
```sql
CREATE DATABASE tithitrack;
```

### 2. Backend (`backend/`)
Copy `backend/.env.example` to `backend/.env` and configure your database, JWT secret, and Gmail App Password, then run:
```bash
cd backend
mvn spring-boot:run
```
Backend runs on `http://localhost:8080`. Swagger UI is at `http://localhost:8080/swagger-ui.html`.

### 3. Frontend (`frontend/`)
Copy `frontend/.env.example` to `frontend/.env`, then run:
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on `http://localhost:5173`.

---

## Running Tests

- **Backend (JUnit 5 + Mockito)**:
  ```bash
  cd backend
  mvn test
  ```
- **Frontend (Vitest + React Testing Library)**:
  ```bash
  cd frontend
  npm test
  npm run build
  ```

---

## Cloud Deployment (Neon + Render + Vercel)

1. **Neon PostgreSQL**: Create a Neon project and copy the JDBC URL (`jdbc:postgresql://<host>/<db>?sslmode=require`), username, and password.
2. **Render (Backend)**: Deploy `backend/` using the included `render.yaml` and `backend/Dockerfile`. Set `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FRONTEND_ORIGIN` (your Vercel URL), `EMAIL_PROVIDER=resend`, `EMAIL_FROM`, and `RESEND_API_KEY`.
3. **Vercel (Frontend)**: Deploy `frontend/` with `VITE_API_BASE_URL=https://<your-render-app>.onrender.com/api`. `frontend/vercel.json` is included for React Router SPA rewrites.
4. **Free-Tier Scheduler Note**: Free hosting tiers may sleep when idle. Use an external cron service (e.g., cron-job.org) to send a daily `POST` request to `https://<your-render-app>.onrender.com/api/reminders/trigger` with header `X-Scheduler-Key: <SCHEDULER_TRIGGER_KEY>`.

# HRMS — Human Resources Management System

**Spring Boot (REST)** + **React (Vite + TypeScript + React Query)**

This project covers **Employee**, **Leave**, and **Document** management.
Business rules live in the backend **Service** layer; the API contract is expressed via **DTOs/Mappers**.
On the frontend, data fetching and client-side logic use **React Query** (custom hooks), while UI is composed from **reusable components**.

---

## 🚀 Features

### Employee Management

- List/search, detail view, create/update
- **Status management**: `ACTIVE / INACTIVE / TERMINATED`
- **Soft terminate**: `DELETE` marks `status=TERMINATED` and sets `endDate=today`
- **Email uniqueness** and **department existence** validations

### Leave Management

- Submit leave requests (server validates workday count)
- **Yearly limit 20 days** (`used + requested ≤ 20`)
- **Shorten end date** (for ongoing leaves, up to **yesterday**)
- **Cancel** (if not started → full cancel; if ongoing → cancel remaining)
- **Summary**: used vs. remaining days

### Document Management

- Per-employee uploads/listing/deletion
- Accepts **PDF/DOCX/JPG/PNG**, **≤ 10MB**
- Static serving via `/files/**`

---

## 🧱 Architecture

```
Backend (Spring Boot)
  controller/        -> REST endpoints
  service/impl/      -> business rules (validation & state transitions)
  repository/        -> DB access (Spring Data JPA)
  entity/enum/       -> domain model
  dto/ + mapper/     -> API contract & transformations
  exception/         -> GlobalExceptionHandler (400/404/409/500)
  config/            -> CORS + static file mapping (/files/**)

Frontend (React + TS + Vite)
  pages/             -> route-level screens
  hooks/             -> data fetching + logic (React Query)
  components/        -> reusable UI
  lib/               -> axios instance, queryClient, theme, utils
  App.tsx            -> route tree
  main.tsx           -> provider bootstrap
```

---

## 🛠️ Setup

### Requirements

- **Backend:** JDK 17+, Gradle, PostgreSQL
- **Frontend:** Node 18+ and npm/pnpm/yarn

### Run Backend

`application.properties` (example):

```properties
server.port=8080

# H2 in-memory (demo)
spring.datasource.url=jdbc:h2:mem:hrms;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.hibernate.ddl-auto=update

# File upload directory
file.upload-dir=uploads

# Ensure your CORS config allows the frontend origin:
# http://localhost:5173
```

Start:

```bash
# inside backend module
./mvnw spring-boot:run
# or
mvn spring-boot:run
```

> Backend default: **[http://localhost:8080](http://localhost:8080)**

### Run Frontend

Create `.env`:

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

Then:

```bash
npm install
npm run dev
```

> Frontend default: **[http://localhost:5173](http://localhost:5173)**

---

## 🔌 API Summary

### Employees

| Method | Path                                               | Description                                              |
| ------ | -------------------------------------------------- | -------------------------------------------------------- |
| GET    | `/api/employees?page=&size=&q=`                    | List employees (**excludes TERMINATED**) + simple search |
| GET    | `/api/employees/{id}`                              | Get one employee                                         |
| POST   | `/api/employees`                                   | Create (email unique + department must exist)            |
| PUT    | `/api/employees/{id}`                              | Update (same checks)                                     |
| PATCH  | `/api/employees/{id}/status?status=...&reason=...` | Update status                                            |
| DELETE | `/api/employees/{id}`                              | Soft terminate (`TERMINATED`, `endDate=today`)           |
| GET    | `/api/employees/terminatedList`                    | Only terminated employees                                |

**Example — Create Employee**

```json
{
  "firstName": "Selim",
  "lastName": "Ozturk",
  "email": "selim@company.com",
  "phone": "5551234567",
  "position": "Software Engineer",
  "departmentId": 1
}
```

### Leaves

| Method | Path                                                   | Description                                             |
| ------ | ------------------------------------------------------ | ------------------------------------------------------- |
| POST   | `/api/leaves/{employeeId}`                             | Create leave (server validates workdays & 20-day limit) |
| GET    | `/api/leaves`                                          | List all leaves (if exposed in your controller)         |
| GET    | `/api/leaves/employee/{employeeId}`                    | Leaves for employee                                     |
| GET    | `/api/leaves/summary/{employeeId}`                     | Summary: used & remaining                               |
| PATCH  | `/api/leaves/{leaveId}/end-date?newEndDate=YYYY-MM-DD` | Shorten end date (rules apply)                          |
| DELETE | `/api/leaves/{leaveId}`                                | Cancel (full/remaining depending on state)              |

**Example — Apply Leave**

```json
{
  "startDate": "2025-08-25",
  "endDate": "2025-08-29",
  "requestedDays": 5
}
```

> **Note:** The backend’s server-side workday calculation currently counts **weekdays only** (weekends excluded). **Public holidays are not deducted on the server**. If the frontend shows holiday-aware counts to users, the server still validates strictly by its own weekday-only rule and will reject mismatches.

### Files

| Method | Path                               | Description                        |
| ------ | ---------------------------------- | ---------------------------------- |
| POST   | `/api/files/upload/{employeeId}`   | Upload file (multipart `file`)     |
| GET    | `/api/files/employee/{employeeId}` | List files for employee            |
| DELETE | `/api/files/{fileId}`              | Delete file                        |
| GET    | `/files/<name>`                    | Static file access (view/download) |

**Upload constraints:** `pdf / docx / jpg / png`, **≤ 10MB**

### Departments

| Method | Path               | Description     |
| ------ | ------------------ | --------------- |
| GET    | `/api/departments` | Department list |

---

## 📐 Key Business Rules

- **Email uniqueness:** duplicate email → **409 Conflict**
- **Department must exist:** missing department → **404 Not Found**
- **Workday calculation:** server validates **weekdays-only** (no public holidays) and requires `requestedDays` to match server calculation; inconsistent requests → **400**
- **Yearly limit:** `used + requested ≤ 20` → otherwise **400**
- **Shorten end date:**

  - `CANCELLED` leave is immutable
  - Fully past leaves are immutable
  - `newEndDate < startDate` and `newEndDate > currentEndDate` are invalid
  - If the leave has started, only **shorten** to at most **yesterday**; if shortened, set `PARTIAL_CANCELLED`

- **Cancel:**

  - Not started → full cancel (`CANCELLED`, `totalDays=0`)
  - Ongoing → cancel remaining (`endDate=yesterday`, `PARTIAL_CANCELLED`)

**Derived field:** `EmployeeResponse.remainingLeaveDays = 20 - SUM(leave.totalDays)` (currently not year-scoped; filtering by year can be added later if needed).

---

## 🖥️ Frontend Notes

- **Providers:** `ThemeProvider` → `QueryClientProvider` → `BrowserRouter` → `App`
- **Axios instance:** `axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL })`
- **React Query defaults:**

  - `refetchOnWindowFocus: false` (no auto refetch when focusing the tab)
  - `retry: 1` (one retry on transient network errors)

**Employees flow (example):**
`EmployeesList.tsx` → `useEmployees(page,size,q)` → `GET /api/employees` via shared axios instance → map/normalize → render in `Table`.
If the server sometimes returns a plain array, the hook normalizes it to a one-page `Page`-like shape to keep the UI stable.

---

## 🔎 Postman & Debug Tips

**Suggested Postman order:**

1. `GET /api/employees`
2. `POST /api/employees` (try duplicate email → expect 409)
3. `PATCH /api/employees/{id}/status?status=TERMINATED`
4. `GET /api/employees/terminatedList`
5. `POST /api/leaves/{employeeId}`
6. `PATCH /api/leaves/{leaveId}/end-date?newEndDate=YYYY-MM-DD`
7. `DELETE /api/leaves/{leaveId}`
8. `POST /api/files/upload/{employeeId}` / `GET /api/files/employee/{employeeId}` / `DELETE /api/files/{fileId}`

**IntelliJ debug (breakpoints):**
`EmployeeController.list` → `EmployeeServiceImpl.search` → `EmployeeMapper.toResponse`

---

## 🐞 Troubleshooting

- **CORS errors:** ensure your CorsConfig allows `http://localhost:5173`; verify `VITE_API_BASE_URL` in `.env`.
- **404 on SPA refresh in prod:** enable “history fallback” (e.g., Nginx `try_files /index.html`).
- **File I/O issues:** `file.upload-dir` must be writable.
- **Potential N+1 on summaries:** if `remainingLeaveDays` becomes slow on large lists, consider pre-aggregated queries or a summary endpoint.

---

## 🗺️ Roadmap

- Public holiday handling **on the server** (holiday calendar integration)
- Real paging/sorting/filtering (Spring Data `Pageable`, sortable columns on the UI)
- Swagger/OpenAPI documentation
- MapStruct for mapper automation
- Security: JWT + role-based access (RBAC), audit logs

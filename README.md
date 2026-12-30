# Student Management System

A full stack Student Management System built with **Java Spring Boot**, **Spring JDBC (JdbcTemplate)**, and **MySQL**, with a responsive **HTML / CSS / JavaScript** frontend. It lets you add, view, search, update, and delete student records through REST APIs. The project is deployed online: the Spring Boot backend runs on **Render** (Docker), the static frontend is also published on **Netlify**, and the production database is **TiDB Cloud Starter** (MySQL-compatible).

## Live Demo

| Deployment | URL |
|---|---|
| **Full application on Render** (REST API + frontend) | https://student-management-system-2ywr.onrender.com |
| **Frontend on Netlify** (static, calls the Render API) | https://ashish-student-management-system.netlify.app |
| **GitHub repository** | https://github.com/Ashishbhardwajofficial/cognevance_student-management-system |

> Render's free instance sleeps after 15 minutes of inactivity — the first request may take 30–60 seconds to wake up. TiDB Cloud Starter scales to zero when idle, so the first query after idle can also take a few extra seconds. The live database contains two sample students (Rahul Sharma, Ashish Kumar Ray).

## Features

- Add a new student with details (name, email, phone, gender, date of birth, course, address)
- View all students in a responsive table with total student count
- View a single student's details by ID
- Update an existing student's information
- Delete a student with confirmation
- Live search across name, email, and course
- Server-side validation (required fields, length limits, email/phone format, future date check)
- Duplicate email detection (HTTP 409 Conflict)
- Centralized error handling with consistent JSON error responses
- Proper HTTP status codes (200, 201, 204, 400, 404, 409, 503)
- Database setup script included

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Backend Framework | Spring Boot 4.2.1 (Spring MVC, Spring JDBC) |
| Data Access | JdbcTemplate + RowMapper (no JPA/Hibernate) |
| Database (local) | MySQL 8 (`mysql-connector-j`) |
| Database (live) | TiDB Cloud Starter — MySQL-compatible, TLS required |
| Frontend | HTML5, CSS3 (Grid/Flexbox, responsive), Vanilla JavaScript (Fetch API) |
| Build Tool | Maven (with Maven Wrapper) |
| Backend hosting | Render — Docker (multi-stage Java 21 image), free plan, Singapore |
| Frontend hosting | Netlify — static publish of `src/main/resources/static` |

## Project Architecture

The application follows a classic layered Spring Boot architecture. The Spring Boot process serves the REST API and also ships the frontend static files (in production the same frontend is additionally published on Netlify, which calls the Render API over CORS). Data is stored in MySQL locally and in TiDB Cloud Starter (MySQL-compatible) in production, accessed through plain JDBC (`JdbcTemplate`).

```mermaid
flowchart TB
    subgraph Browser["Frontend (HTML + CSS + JS)"]
        UI["index.html + style.css"]
        JS["script.js (Fetch API)"]
        UI --> JS
    end

    subgraph SpringBoot["Spring Boot Application"]
        C["StudentController<br/>@RestController /api/students"]
        S["StudentService<br/>validation, duplicate check, business rules"]
        D["StudentDAO<br/>JdbcTemplate + RowMapper"]
        E["GlobalExceptionHandler<br/>@RestControllerAdvice (400 / 404 / 409 / 503)"]
        W["WebConfig<br/>CORS"]
        C --> S --> D
        C -. exceptions .-> E
    end

    DB[("MySQL local / TiDB Cloud (live)<br/>student_db.students")]
    JS -->|"HTTP + JSON"| C
    D -->|"JDBC prepared statements"| DB
```

| Layer | Class / File | Responsibility |
|---|---|---|
| Presentation (frontend) | `static/index.html`, `css/style.css`, `js/script.js` | Dashboard, form, table, search; calls the API with `fetch` |
| Controller | `controller/StudentController.java` | Maps HTTP verbs to service calls, returns `ResponseEntity` with proper status codes |
| Service | `service/StudentService.java` | Input normalization and validation, duplicate-email rules, not-found handling |
| Data Access | `dao/StudentDAO.java` | `JdbcTemplate` CRUD with `RowMapper` and parameterized SQL |
| Error handling | `exception/GlobalExceptionHandler.java` + custom exceptions | Converts exceptions into a consistent `ErrorResponse` JSON |
| Configuration | `config/WebConfig.java`, `application.properties` | CORS allow-list, datasource and port configuration |

**Request flow (e.g. `POST /api/students`):** `script.js` sends JSON → `StudentController` → `StudentService` (validate + duplicate email check) → `StudentDAO` (`INSERT` with prepared statement) → MySQL → saved `Student` (with generated `studentId`) returned as `201 Created`. Errors bubble up to `GlobalExceptionHandler` and return `{ timestamp, status, error, message }`.

## Project Structure

```
student-management-system/
├── database/
│   └── student_db.sql                     # Database + table setup script
├── screenshots/                           # UI screenshots of the running app
├── src/
│   ├── main/
│   │   ├── java/com/cognevance/sms/
│   │   │   ├── StudentManagementSystemApplication.java
│   │   │   ├── config/WebConfig.java      # CORS configuration
│   │   │   ├── controller/StudentController.java
│   │   │   ├── dao/StudentDAO.java        # JdbcTemplate CRUD
│   │   │   ├── exception/                 # Custom exceptions + global handler
│   │   │   ├── model/Student.java
│   │   │   └── service/StudentService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/style.css
│   │           └── js/script.js
│   └── test/java/com/cognevance/sms/
│       └── StudentManagementSystemApplicationTests.java
├── Dockerfile                             # Multi-stage Java 21 build used by Render
├── .dockerignore
├── netlify.toml                           # Netlify static frontend config
└── pom.xml
```

## Database Setup

1. Make sure MySQL is running on `localhost:3306`.
2. Run the setup script (creates the `student_db` database and `students` table):

```bash
mysql -u root -p < database/student_db.sql
```

Or open `database/student_db.sql` in MySQL Workbench and execute it.

The `students` table has a `UNIQUE` constraint on `email`, which is also validated in the service layer before insert/update.

## Configuration

Configuration lives in `src/main/resources/application.properties`:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/student_db}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
server.port=${PORT:8080}
app.cors.allowed-origins=http://localhost:8080,http://127.0.0.1:8080
```

The database password is **not stored in the repository**. Provide it locally through the `DB_PASSWORD` environment variable (or put it in your local copy of `application.properties` without committing that change). For deployment, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `PORT` as environment variables.

## How to Run

The repository contains no credentials, so set your local MySQL password first.

Windows (PowerShell):

```powershell
$env:DB_PASSWORD="your-mysql-password"
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
export DB_PASSWORD="your-mysql-password"
./mvnw spring-boot:run
```

Open **http://localhost:8080** in the browser. The frontend is served by Spring Boot itself.

## Workflow

1. The browser loads `index.html`, `style.css`, and `script.js` from Spring Boot's static resources.
2. On page load, `script.js` calls `GET /api/students` and renders the table + total count.
3. Submitting the form sends `POST /api/students` (or `PUT /api/students/{id}` when editing) as JSON.
4. `StudentController` → `StudentService` (validation, duplicate-email check) → `StudentDAO` (JdbcTemplate prepared statements) → MySQL.
5. Success responses update the UI; errors return a JSON body `{ timestamp, status, error, message }` that the frontend displays in an alert.

## REST API

Base URL (local): `http://localhost:8080/api/students`  
Base URL (live, Render): `https://student-management-system-2ywr.onrender.com/api/students`

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| POST | `/api/students` | Create a student | `201 Created` + student JSON | 400, 409 |
| GET | `/api/students` | List all students | `200 OK` + array | 503 |
| GET | `/api/students/{id}` | Get one student | `200 OK` + student JSON | 400, 404 |
| PUT | `/api/students/{id}` | Update a student | `200 OK` + updated student JSON | 400, 404, 409 |
| DELETE | `/api/students/{id}` | Delete a student | `204 No Content` | 400, 404 |

### Student JSON

```json
{
  "studentId": 1,
  "firstName": "Aarav",
  "lastName": "Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "gender": "Male",
  "dateOfBirth": "2004-05-15",
  "course": "B.Tech CSE",
  "address": "Pune, Maharashtra"
}
```

### Create Example

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Aarav","lastName":"Sharma","email":"aarav.sharma@example.com","phone":"9876543210","gender":"Male","dateOfBirth":"2004-05-15","course":"B.Tech CSE","address":"Pune, Maharashtra"}'
```

### Error Response Example

```json
{
  "timestamp": "2026-12-30T10:15:30",
  "status": 409,
  "error": "Conflict",
  "message": "A student with this email already exists"
}
```

| Status | Meaning |
|---|---|
| 400 | Validation error / malformed JSON / invalid path parameter |
| 404 | Student not found |
| 409 | Duplicate email |
| 503 | Database connection or query failure |

## Validation Rules

| Field | Rule |
|---|---|
| firstName | Required, max 50 chars |
| lastName | Required, max 50 chars |
| email | Required, valid format, max 100 chars, unique (case-insensitive) |
| phone | Optional, 10–15 digits only |
| gender | Optional, one of `Male`, `Female`, `Other` |
| dateOfBirth | Optional, `yyyy-MM-dd`, cannot be in the future |
| course | Required, max 100 chars |
| address | Optional, max 255 chars |

Validation is enforced on both the frontend (HTML5 `required`, `type`, `pattern`, `maxlength`) and the backend (`StudentService.validateAndNormalize`).

## Testing

Both the REST API and the browser UI were verified against a live MySQL database.

**Backend / API tests:**

| Scenario | Result |
|---|---|
| List, create (201), fetch by id (200), update (200), delete (204) | Passed |
| Missing id → 404, invalid id → 400, duplicate email → 409 | Passed |
| Empty/missing fields, invalid email/phone/gender, future/malformed date → 400 | Passed |
| Update edge cases: own email allowed, another student's email → 409 | Passed |
| Database unreachable → 503 JSON error from `GlobalExceptionHandler` | Passed |
| Static files `/`, `/css/style.css`, `/js/script.js` served with 200 | Passed |

**Browser E2E tests (headless Chrome, 39 checks):**

| Area | Verified behaviour |
|---|---|
| Dashboard & table | Student count and all students rendered from the API |
| HTML5 validation | Required fields, email type, phone pattern, future-date `max` block invalid submits |
| Add | Submit → 201 → success alert → row added → form reset |
| Duplicate email | Backend 409 message shown in alert, no row added |
| Search | Filters by name/email/course, empty state shows "No students found", clearing restores all |
| Edit | Click Edit → populated form → PUT → alert → table refreshed |
| Delete | Confirm dialog → DELETE → success alert → row removed, count updated |
| Responsive | 390px viewport: form becomes single column, table scrolls horizontally |
| Console / Network | No unexpected JS errors, no failed requests |

**Live deployment verification (Render + Netlify + TiDB Cloud):**

| Check | Result |
|---|---|
| Render `/` (HTML) and `/api/students` return 200 with the 2 seeded students | Passed |
| Render CRUD round-trip: create (201), update (200), duplicate email (409), delete (204) | Passed |
| CORS preflight from `https://ashish-student-management-system.netlify.app` allowed on Render | Passed |
| Netlify frontend headless-Chrome E2E (18 checks): loads 2 rows + count, add via form, delete via UI, calls Render API (`GET` 200, `OPTIONS` 200, `POST` 201, `DELETE` 204), no console errors | Passed (18/18) |
| Final database state after test cleanup: 2 sample students (Rahul Sharma, Ashish Kumar Ray) | Verified |

## Screenshots

All screenshots were captured from the running application (`http://localhost:8080`) in Chrome; the live deployments above serve the same UI.

### Home — dashboard, add form and student records

![Home page](screenshots/home.png)

### Add Student form

![Add Student form](screenshots/add-student.png)

### Update (Edit) Student mode

![Edit Student mode](screenshots/edit-student.png)

### Search results

![Search students](screenshots/search.png)

### Mobile responsive view (390 × 844)

![Mobile responsive view](screenshots/mobile-responsive.png)

## Deployment

### Live URLs

| Service | Platform | URL |
|---------|----------|-----|
| Full application (API + frontend) | Render (Docker, free plan, Singapore) | https://student-management-system-2ywr.onrender.com |
| Frontend (static, calls the Render API) | Netlify | https://ashish-student-management-system.netlify.app |
| Database | TiDB Cloud Starter (MySQL-compatible, free) | host `gateway01.ap-northeast-1.prod.aws.tidbcloud.com`, port `4000`, database `student_db` |

> Render free instances sleep after 15 minutes of inactivity, so the first request may take 30–60 seconds. TiDB Cloud Starter scales to zero when idle, so the first query after idle can take a few extra seconds.

### Cloud architecture

```
Browser
  ├── https://ashish-student-management-system.netlify.app   (static HTML/CSS/JS on Netlify)
  │        └── fetch → https://student-management-system-2ywr.onrender.com/api/students  (CORS enabled)
  └── https://student-management-system-2ywr.onrender.com    (Spring Boot jar: REST API + same frontend)
           └── JDBC over TLS → TiDB Cloud Starter (student_db)
```

The frontend uses relative `/api/students` calls on Render and localhost. Only when served from `*.netlify.app` does `script.js` point to the Render API URL. CORS on Render allows the Netlify origin through the `APP_CORS_ALLOWED_ORIGINS` environment variable.

### Render Web Service (Docker)

1. Push the repository to GitHub (public).
2. Create a **Web Service** → *Public Git repository* → `https://github.com/Ashishbhardwajofficial/cognevance_student-management-system` → branch `main`.
3. Runtime: **Docker** (uses the root `Dockerfile`), region Singapore, plan Free, health check path `/`.
4. Environment variables:
   - `DB_URL` = `jdbc:mysql://<host>:4000/student_db?sslMode=REQUIRED` (TiDB Cloud requires TLS)
   - `DB_USERNAME`, `DB_PASSWORD` (from TiDB Cloud → Connect)
   - `APP_CORS_ALLOWED_ORIGINS` = `https://ashish-student-management-system.netlify.app`
   - `PORT` is injected by Render automatically.
5. Auto-deploy is enabled: every push to `main` triggers a new build.

### Netlify (frontend)

1. The static frontend is published from `src/main/resources/static` (configured in `netlify.toml`), no build command needed:
   ```bash
   npx netlify-cli deploy --prod --dir=src/main/resources/static --site=<site-id>
   ```
2. CORS for the Netlify origin is already configured on Render via `APP_CORS_ALLOWED_ORIGINS`.

### Database setup

Run `database/student_db.sql` on the cloud MySQL/TiDB instance. For the live demo, two sample students (Rahul Sharma and Ashish Kumar Ray) were inserted into `student_db.students`.

## GitHub Repository Preparation

- Repository name required by the assignment: **`cognevance_student-management-system`** (format `cognevance_projectName`)
- Repository: **https://github.com/Ashishbhardwajofficial/cognevance_student-management-system** (public)
- Deployment: **Render** (Spring Boot API + static frontend, Docker) + **Netlify** (static frontend) + **TiDB Cloud Starter** (MySQL-compatible database)
- `.gitignore` excludes `target/`, IDE folders, log files and `.env`. No credentials are committed: `application.properties` reads the database password from the `DB_PASSWORD` environment variable and stores no password value. Cloud credentials live only in Render environment variables.

## Assignment Deliverables Checklist

Mapping to the company task list (`whattobuild.txt`):

| Requirement | Where / Status |
|---|---|
| Separate GitHub repository named `cognevance_projectName` | `cognevance_student-management-system` — https://github.com/Ashishbhardwajofficial/cognevance_student-management-system |
| Complete frontend and backend source code | `src/main/java` (backend), `src/main/resources/static` (frontend) |
| Database setup | `database/student_db.sql` |
| Screenshots / demo | `screenshots/` folder + live URLs in [Live Demo](#live-demo) |
| Deployment links | Render: https://student-management-system-2ywr.onrender.com · Netlify: https://ashish-student-management-system.netlify.app |
| Project documentation | This README (setup, technologies, APIs, workflow, testing, deployment) |
| 1. Responsive frontend pages using HTML, CSS, JavaScript | `index.html`, `style.css`, `script.js` — responsive desktop + mobile layout |
| 2. Backend APIs using Java Spring Boot | Spring Boot 4.2.1 REST API (`StudentController`, `/api/students`) |
| 3. CRUD operations for student records | `POST` / `GET` / `PUT` / `DELETE` on `/api/students` |
| 4. Store data in MySQL database | MySQL 8 locally; TiDB Cloud Starter (MySQL-compatible) in production |
| 5. Forms for adding, updating, deleting students | Add/Update form with edit mode, delete with confirmation |
| 6. Deploy the application online | Live on Render (backend + frontend) and Netlify (frontend) |
| 7. Prepare screenshots and project documentation | Screenshots embedded above + this README |

## Submission Notes

- **GitHub repository:** https://github.com/Ashishbhardwajofficial/cognevance_student-management-system
- **Live deployment links:**
  - Full application (Render): https://student-management-system-2ywr.onrender.com
  - Frontend (Netlify): https://ashish-student-management-system.netlify.app
- Submit the repository link and deployment links to `support@cognevance.online` along with your experience, review, and suggestions.
- Screenshots are in `screenshots/` and embedded above.

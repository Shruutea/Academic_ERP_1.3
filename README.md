# Academic ERP – 1.3 Student Course Selection

Spring Boot (Java 17) + MySQL backend, React (Vite) frontend, Google OAuth login with two roles:

| Role | Who | Can do |
|---|---|---|
| **STUDENT** (normal user) | Gmail present in the `student` table | See all courses (professor, prerequisites, seats), select 4–6 courses, save |
| **ADMIN** | Gmail listed in `app.admin-emails` | See seats per course, who enrolled where, each student's selection; reset a student's selection |

```
academic-erp/
├── backend/     Spring Boot REST API (port 8080)
├── frontend/    React app (port 5173)
└── database/    create_ / alter_ / insert_ / drop_ academic_erp.sql
```

---

## 1. Google OAuth client (one-time)

1. Go to https://console.cloud.google.com → create/select a project.
2. **APIs & Services → OAuth consent screen** → External → fill app name + your email → add **both** Gmail accounts (admin + student) as **Test users**.
3. **APIs & Services → Credentials → Create credentials → OAuth client ID** → *Web application*.
   - Authorized JavaScript origins: `http://localhost:5173` **and** `http://localhost`
   - (No redirect URI needed: we use the Google button + ID token.)
4. Copy the **Client ID** (`xxxx.apps.googleusercontent.com`).

## 2. Database

```bash
mysql -u root -p < database/create_academic_erp.sql
mysql -u root -p < database/alter_academic_erp.sql
# edit insert_academic_erp.sql first: put YOUR student Gmail instead of your.student.email@gmail.com
mysql -u root -p < database/insert_academic_erp.sql
```
To start over: `mysql -u root -p < database/drop_academic_erp.sql`, then run the three again.

## 3. Backend

Edit `backend/src/main/resources/application.properties` (or set the environment variables):

| Property | Put |
|---|---|
| `spring.datasource.username/password` | your MySQL login |
| `google.client-id` | the Client ID from step 1 |
| `app.admin-emails` | your **admin** Gmail (comma-separate for more) |
| `jwt.secret` | any random string ≥ 32 characters |

```bash
cd backend
mvn spring-boot:run          # or run AcademicErpApplication from IntelliJ
```

## 4. Frontend

```bash
cd frontend
cp .env.example .env         # put the same Client ID in VITE_GOOGLE_CLIENT_ID
npm install
npm run dev                  # open http://localhost:5173
```

## 5. Demo script

**Normal flow (student Gmail)**
1. Sign in → lands on *Course Selection*.
2. CS503 is greyed out ("Select CS501 first"). Tick CS501 → CS503 unlocks.
3. Pick e.g. CS501, CS502, CS503, CS506 → counter goes green → **Save selection** → success message, seat counts update.
4. Untick CS501 → CS503 (and anything needing it) is unticked automatically.

**Exception flows**
- CS509 shows *Course is full* (2/2, seeded).
- Fewer than 4 / more than 6 → Save is disabled / boxes are blocked.
- Sign in with a Gmail that is neither admin nor student → *"not registered"* (403).
- Logged in as student, open `http://localhost:5173/admin` → *Access denied*.
- Backend validation directly (Postman / curl, using the token from browser localStorage `erp_auth`):
  ```bash
  TOKEN=...   # value of "token"
  # too few courses -> 400
  curl -X PUT localhost:8080/api/student/courses -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"courseIds":[1,2,3]}'
  # prerequisite missing (CS505 needs CS503) -> 400 with details
  curl -X PUT localhost:8080/api/student/courses -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"courseIds":[1,2,4,5]}'
  # full course -> 400
  curl -X PUT localhost:8080/api/student/courses -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"courseIds":[1,2,4,9]}'
  # course id does not exist -> 404
  curl -X PUT localhost:8080/api/student/courses -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"courseIds":[1,2,3,999]}'
  # malformed JSON -> 400 ; student calling admin API -> 403 ; no token -> 401
  curl localhost:8080/api/admin/students -H "Authorization: Bearer $TOKEN"
  ```

**Admin flow (admin Gmail)**
- *Courses* tab → seats per course → **Students** shows who enrolled.
- *Students* tab → COMPLETE/INCOMPLETE status → **View** / **Reset**.

## REST API

| Method | URL | Role | Purpose |
|---|---|---|---|
| POST | `/api/auth/google` | public | `{idToken}` → `{token, role, email, name}` |
| GET | `/api/courses` | ADMIN, STUDENT | all courses + professor + prerequisites + seats |
| GET | `/api/courses/rules` | ADMIN, STUDENT | `{minCourses, maxCourses}` |
| GET | `/api/student/me` | STUDENT | my details + my selected courses |
| PUT | `/api/student/courses` | STUDENT | `{courseIds:[…]}` save my whole selection |
| GET | `/api/admin/students` | ADMIN | students + selection count/status |
| GET | `/api/admin/students/{id}/courses` | ADMIN | one student's selection |
| DELETE | `/api/admin/students/{id}/courses` | ADMIN | reset a student's selection |
| GET | `/api/admin/courses/{id}/students` | ADMIN | students enrolled in a course |

## Troubleshooting

- **Google button: "origin not allowed" / 400** → add `http://localhost:5173` to Authorized JavaScript origins; wait a few minutes.
- **Login says "Invalid Google token"** → backend `google.client-id` ≠ frontend `VITE_GOOGLE_CLIENT_ID`.
- **"not registered"** → the student's Gmail in the `student` table must match exactly; admin Gmail must be in `app.admin-emails`.
- **CORS error** → `app.frontend-url` must be exactly `http://localhost:5173`.
- **`WeakKeyException`** → `jwt.secret` is shorter than 32 characters.

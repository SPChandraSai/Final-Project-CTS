# Demo - New Joiners API

Spring Boot project that lists employees who joined on a specific date.

## Endpoint

- `GET /employees/new-joiners?date=YYYY-MM-DD` (authenticated)
- `POST /employees` (ADMIN only via Basic Auth, multipart with passport photo)

## Admin Security

- Admin username and password are configured in `src/main/resources/application.properties`:
  - `app.security.admin.username`
  - `app.security.admin.password`

## Frontend

- Open `http://localhost:8082/` in your browser.
- Use the `Login` section first.
- After successful login, the `Employee Details` section is shown.
- Use the top form to add employees (including `department` and passport photo).
- Select a date and click `Search` to view joined employees with their uploaded photos.

Create request example (multipart fields):

```text
employeeCode=EMP010
firstName=Anita
lastName=Das
dateOfJoining=2026-05-29
department=Operations
photo=@C:\path\to\passport.jpg
```

Example:

```text
GET /employees/new-joiners?date=2026-05-29
```

## MySQL Setup

1. Create the database configured in `src/main/resources/application.properties` (`spring.datasource.url`).
2. Update credentials in `src/main/resources/application.properties`:
   - `spring.datasource.username`
   - `spring.datasource.password`

On startup, the app runs:
- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`

`employees.photo` is stored as a MySQL `BLOB` column.
If the uploaded image is larger than a BLOB can hold, the app automatically compresses/resizes it before saving.

## Run

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

## Quick Check

```powershell
curl "http://localhost:8082/employees/new-joiners?date=2026-05-29"
curl -u admin:admin123 -F "employeeCode=EMP010" -F "firstName=Anita" -F "lastName=Das" -F "dateOfJoining=2026-05-29" -F "department=Operations" -F "photo=@C:\\path\\to\\passport.jpg" "http://localhost:8082/employees"
```

Browser check:

```text
http://localhost:8082/
```


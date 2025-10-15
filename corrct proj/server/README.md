# EMS Server (Spring Boot + MongoDB + JWT)

## Prereqs
- Java 21
- Maven 3.9+
- MongoDB Server (running locally on `mongodb://localhost:27017` or set `MONGODB_URI`)
- Set a **base64**-encoded `JWT_SECRET` (at least 256-bit) OR keep the default dev secret for local testing only.

## Run
```bash
# from server/
mvn spring-boot:run
```

### Default users
- admin / admin123 (ROLE_ADMIN)
- hr / hr123 (ROLE_HR)
- employee / emp123 (ROLE_EMPLOYEE)

## API
- `POST /api/auth/register {username, email, password, role}`
- `POST /api/auth/login {username, password}` -> `{token, username, roles}`
- `POST /api/auth/forgot-password {username}` -> `{resetToken}` (for demo; normally emailed)
- `POST /api/auth/reset-password {token, newPassword}`

### Employees
- `GET /api/employees` (auth)
- `GET /api/employees/{employeeId}` (auth)
- `GET /api/employees/search?q=alice` (auth)
- `GET /api/employees/by-department/{deptId}` (auth)
- `POST /api/employees` (ADMIN/HR)
- `PUT /api/employees/{employeeId}` (ADMIN/HR)
- `DELETE /api/employees/{employeeId}` (ADMIN/HR)

### Departments
- `GET /api/departments` (ADMIN/HR)
- `POST /api/departments` (ADMIN/HR)
- `PUT /api/departments/{id}` (ADMIN/HR)
- `DELETE /api/departments/{id}` (ADMIN/HR)

# POC 6: Spring Boot + MongoDB + Angular + JWT

## 1) Install prerequisites (Windows)
- **Java 21** (Temurin or Oracle). Verify: `java -version`.
- **Maven 3.9+**. Verify: `mvn -v`.
- **MongoDB 6+** (Server + optional Compass). Start the MongoDB service.
- **Node.js 18+** (LTS). Verify: `node -v` and `npm -v`.
- **Angular CLI**: `npm i -g @angular/cli`.

## 2) Configure environment
- Create a **Base64**-encoded JWT secret (dev-only example):  
  `setx JWT_SECRET c2VjcmV0LXNlY3JldC1zZWNyZXQtc2VjcmV0LXNlY3JldA==`
- (Optional) Mongo URI:  
  `setx MONGODB_URI mongodb://localhost:27017/emsdb`

## 3) Run backend
```bash
cd server
mvn spring-boot:run
```
The server runs on http://localhost:8080

Seeded users:
- admin/admin123 (ADMIN)
- hr/hr123 (HR)
- employee/emp123 (EMPLOYEE)

## 4) Run frontend
```bash
cd client
npm install
npm start
```
The client runs on http://localhost:4200

## 5) Features covered
- Employee CRUD (search by ID/name/department)
- Department CRUD
- JWT login, role-based access (ADMIN/HR can mutate; all auth users can read)
- Forgot/reset password (returns reset token in response for demo)

## Notes
- This is a POC. In production, send reset tokens via email and rotate secrets.
- To change API base URL, edit `client/src/environments/environment.ts`.

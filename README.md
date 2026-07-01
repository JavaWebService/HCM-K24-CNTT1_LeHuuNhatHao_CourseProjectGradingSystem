# Course Project Grading System

Spring Boot RESTful API for course management and project grading. The implementation follows the attached SRS and grading spreadsheet: JWT access tokens, refresh token rotation, logout access-token blacklist, Redis production blacklist profile, role-based authorization, CRUD users/courses, enrollment, project submission, grading, lecture-material upload, change/forgot/reset password, AOP logging, and unit tests.

## Technology

- Java 17
- Spring Boot 3.3.13
- Spring Web, Validation, Spring Data JPA, Spring Security, Spring AOP
- JWT using JJWT
- H2 database by default; MySQL profile included
- Redis profile for production token blacklist
- JUnit 5, Mockito, MockMvc

## Run in IntelliJ

1. Open this project folder.
2. Configure Project SDK as Java 17.
3. Reload Maven.
4. Run `CourseProjectGradingApplication`.
5. Open `http://localhost:8080/h2-console` for H2.

H2 connection values:

```text
JDBC URL: jdbc:h2:mem:coursegradingdb
User Name: sa
Password: leave blank
```

Terminal commands:

```bash
mvn clean test
mvn spring-boot:run
```

## Sample users

| Role | Username | Password |
|---|---|---|
| ADMIN | admin | admin123 |
| LECTURER | lecturer | lecturer123 |
| STUDENT | student | student123 |

## Redis blacklist profile

The default `local` profile uses an in-memory blacklist so the project starts without additional infrastructure. The `redis` profile implements the advanced requirement using Redis, with keys that expire at exactly the same time as the JWT access token.

Start Redis:

```bash
docker compose up -d redis
```

Run with Redis enabled:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=redis
```

## MySQL profile

Create or allow the application to create the database automatically, then edit credentials in `src/main/resources/application-mysql.yml` when necessary.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Use both MySQL and Redis with this profile list:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql,redis
```

## API overview

| Role | Method | Endpoint | Purpose |
|---|---|---|---|
| Public | POST | `/api/v1/auth/register` | Register a student account |
| Public | POST | `/api/v1/auth/login` | Login and receive access/refresh tokens |
| Public | POST | `/api/v1/auth/refresh` | Rotate refresh token and create a new access token |
| Authenticated | POST | `/api/v1/auth/logout` | Blacklist current access token and delete refresh tokens |
| Authenticated | POST | `/api/v1/auth/change-password` | Change password and revoke refresh sessions |
| Public | POST | `/api/v1/auth/forgot-password` | Generate a password reset token |
| Public | POST | `/api/v1/auth/reset-password` | Reset password using reset token |
| Admin | CRUD | `/api/v1/admin/users` | Manage user accounts with search/pagination |
| Admin | CRUD | `/api/v1/admin/courses` | Manage courses with search/pagination |
| Public | GET | `/api/v1/courses` | List active courses |
| Student | POST | `/api/v1/student/courses/{courseId}/enroll` | Enroll in a course |
| Student | POST | `/api/v1/student/submissions/repository` | Submit GitHub/repository URL |
| Student | POST | `/api/v1/student/submissions/upload` | Upload PDF/DOC/DOCX report |
| Lecturer | POST | `/api/v1/lecturer/grades` | Grade a submitted project (0-100) |
| Lecturer | POST | `/api/v1/lecturer/materials` | Upload lecture material |

All secured requests require:

```http
Authorization: Bearer <accessToken>
```

## File upload behavior

The default local adapter stores PDF, DOC, and DOCX files under `uploads/` and exposes them at `/files/**`. The limit is 15MB per file. A complete Cloudinary adapter is also included; activate it with the `cloudinary` profile after setting `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, and `CLOUDINARY_API_SECRET`. Both adapters use the same `FileStorageService` contract.

## Cloudinary upload profile

```bash
CLOUDINARY_CLOUD_NAME=your_cloud_name CLOUDINARY_API_KEY=your_api_key CLOUDINARY_API_SECRET=your_api_secret mvn spring-boot:run -Dspring-boot.run.profiles=cloudinary
```

## Password reset behavior

For this coursework project, `app.password-reset.expose-token=true` makes the generated token available in the response, so the reset-password workflow can be verified in Postman without an email provider. Set it to `false` and connect an email sender for a production deployment.

## Postman

Import:

```text
postman/Course_Project_Grading_API.postman_collection.json
```

Login requests store `accessToken` and `refreshToken` into collection variables automatically. Before calling a role-protected request, login using the matching sample account.

## Tests

The project includes 10 tests:

- `CourseServiceTest`: 5 Mockito service tests.
- `AuthControllerTest`: 5 MockMvc controller tests.

Run all tests:

```bash
mvn test
```

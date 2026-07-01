# SRS and Grading Coverage Matrix

| Requirement | Implementation |
|---|---|
| FR-01 Login/JWT | `POST /api/v1/auth/login`, BCrypt 12, JWT claims with username/userId/role |
| FR-02 Refresh token rotation | `POST /api/v1/auth/refresh`, DB-persisted refresh token, old token revoked, new token returned |
| FR-03 Logout/Revoke | `POST /api/v1/auth/logout`, access token blacklist plus refresh-token deletion |
| FR-04 Student registration | `POST /api/v1/auth/register`, unique username/email and validation |
| FR-05 User/Course CRUD/search/pagination | `/api/v1/admin/users`, `/api/v1/admin/courses` |
| FR-06 Course enrollment | `POST /api/v1/student/courses/{courseId}/enroll` |
| FR-07 Project submission | Repository URL and multipart PDF/DOC/DOCX upload endpoints |
| FR-08 Grade/feedback | `POST /api/v1/lecturer/grades`, score 0-100, `GRADED` status |
| FR-09 Lecture material upload | `POST /api/v1/lecturer/materials` |
| FR-10 Change/forgot password | Change, forgot, reset endpoints and password-reset token persistence |
| AOP | Request entry, service execution timing, grade event, and exception log advice |
| Unit tests | 5 Mockito service tests and 5 MockMvc controller tests |
| AF3 Redis | `redis` profile uses `StringRedisTemplate` with TTL equal to access-token expiry |

## Roles

- `ADMIN`: User and course administration.
- `LECTURER`: Submission listing, grading, lecture material upload.
- `STUDENT`: Course enrollment and project submission.

## Submission state handling

New submissions are created as `SUBMITTED` before the course deadline or `LATE` after it. Only `SUBMITTED` and `LATE` records can be transitioned to `GRADED` by a lecturer.

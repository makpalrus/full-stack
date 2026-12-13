# QuadLingo Automated Test Report

**Verified:** December 14, 2026, using Java 17.0.21.1.  
**Command:** `.\mvnw.cmd -DforkCount=0 test` (Windows PowerShell).  
**Result:** `BUILD SUCCESS`.

## Results

| Test suite | Tests | Failures | Errors |
|---|---:|---:|---:|
| `AuthSecurityApiTest` | 12 | 0 | 0 |
| `GameServiceTest` | 7 | 0 | 0 |
| `UserServiceTest` | 5 | 0 | 0 |
| **Total** | **24** | **0** | **0** |

## Coverage

- BCrypt password hashing and verification.
- Public home endpoint and registration with valid data, invalid data, and missing CSRF token.
- Login success and failure redirects, plus logout.
- API access without authentication, learner access to admin API, administrator access, and CSRF rejection for admin writes.
- Game scoring, progress, life handling, reward limits, and user service behavior.

The authentication and API tests use the real `SecurityConfig`; services and repositories are mocked. They run without PostgreSQL or Docker. API authorization for `/api/admin/**` is enforced by both Spring Security and the controller checks.

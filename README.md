# QuadLingo

QuadLingo is a web application for English speakers learning Kazakh. Learners study vocabulary and grammar, complete lessons and quizzes, and track their progress.

## Links

- [Live application](https://quadlingo.onrender.com/)
- [GitHub repository](https://github.com/makpalrus/full-stack)
- [Automated test report](docs/TEST_REPORT2.md)

## Features

- Registration, login, logout, and learner profiles
- Vocabulary search and filtering, saved words, pronunciation, and review cards
- Lessons, quizzes, grammar practice, sentence building, and a placement test
- Speaking practice and an optional AI tutor
- Progress tracking, daily goals, achievements, and mini-games
- Administrator tools for managing learning content and users

## Technology

- **Frontend:** React 18, HTML, CSS, and JavaScript
- **Backend:** Java 17, Spring Boot 3, Spring MVC, Spring Security, and Spring Data JPA
- **Database:** PostgreSQL 16 with Flyway migrations
- **Tools:** Maven Wrapper, Docker Compose, and Swagger/OpenAPI

The browser calls the Spring Boot API. The backend handles authentication and business logic, then reads and writes data in PostgreSQL.

## Run locally with Docker

Install Docker Desktop with Docker Compose. Internet access is needed to download images and dependencies. The browser also loads React from unpkg.

1. Open PowerShell in the project directory and create the local environment file if it does not exist.

~~~powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
~~~

2. Open `.env` and replace the `REPLACE_...` values with private passwords of at least 12 characters. Set `OPENAI_API_KEY=` if you do not use the AI tutor or speaking practice. Keep this file private.

3. Start the application and database.

~~~powershell
docker compose up --build
~~~

4. Open [http://localhost:8080](http://localhost:8080).

To stop the containers, run

~~~powershell
docker compose down
~~~

The database is stored in the `quadlingo_data` Docker volume.

## Accounts and configuration

| Variable | Purpose |
| --- | --- |
| `POSTGRES_PASSWORD` | Local database password |
| `QUADLINGO_ADMIN_EMAIL` | Administrator email |
| `QUADLINGO_ADMIN_PASSWORD` | Administrator bootstrap password |
| `QUADLINGO_DEMO_USERS_ENABLED` | Enables creation of ten demo learners |
| `QUADLINGO_DEMO_USERS_PASSWORD` | Password for demo learners |
| `OPENAI_API_KEY` | Optional OpenAI API key |
| `OPENAI_MODEL` | OpenAI model name |

Docker Compose requires the three password variables above to be set. The administrator is created when the email and a password of at least 12 characters are configured. New registrations receive the USER role.

With demo seeding enabled, accounts use emails from `learner01@quadlingo.local` to `learner10@quadlingo.local` and the configured demo password. Existing accounts are preserved. Passwords are stored using BCrypt. Tutor and speaking requests may send learner input to OpenAI when configured.

## Database

Flyway runs the schema and seed migrations in `src/main/resources/db/migration` at startup. Hibernate validates the schema.

For pgAdmin, connect to `localhost` on port `5433`, database `quad`, as user `postgres`. Use the password from `POSTGRES_PASSWORD`.

## API documentation

With the application running, open [Swagger UI](http://localhost:8080/swagger-ui.html) or the [OpenAPI JSON](http://localhost:8080/v3/api-docs). Sign in in the same browser to access protected endpoints. Write requests require the current CSRF token.

## Tests

Install Java 17, then run from the project directory.

~~~powershell
.\mvnw.cmd test
~~~

On macOS or Linux, run

~~~bash
./mvnw test
~~~

The [test report](docs/TEST_REPORT2.md) records the reported results and describes the scope of the tests.

## Deployment

The project includes a Dockerfile and a Render Blueprint in `render.yaml`. The Blueprint provisions a web service and PostgreSQL database. Configure any optional secrets in the hosting dashboard.

## Project structure

~~~text
src/main/java/org/example/quadlingo/
  config/       Security and account setup
  controller/   Web pages and API endpoints
  repository/   Database access
  service/      Business logic
src/main/resources/
  static/react/  React pages and scripts
  templates/   Server templates
  db/migration/ Database migrations and seed data
src/test/        Automated tests
docs/            Project reports
~~~

Link for project: https://quadlingo.onrender.com/
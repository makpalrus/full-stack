# QuadLingo — Diploma Project Report

**Project:** A web application that teaches Kazakh to English-speaking learners  
**Prepared:** December 14, 2026

## 1. Project purpose

QuadLingo brings the main steps of learning Kazakh into one web application: vocabulary, lessons, grammar, practice, quizzes, review, and progress tracking. The interface is in English for the intended audience. New vocabulary is shown in Kazakh with its English translation and example sentences.

## 2. Requirements

### Functional requirements

- Register, sign in, and manage a learner profile.
- Browse Kazakh words by topic and level, see English translations and examples, and save words.
- Study lessons and grammar lectures, complete their quizzes, and track lesson progress.
- Take quizzes and review scores, answers, and learning progress.
- Take a placement test and receive a suggested starting level from A1 to B2.
- Practice Kazakh sentence order and conversation scenarios.
- Use review cards, daily goals, and study streak tracking.
- Play mini-games and use the lives/reward mechanic.
- View the leaderboard and certificate eligibility.
- Optionally use an AI tutor powered by the OpenAI API.
- Let administrators manage learning content and review statistics.

### Non-functional requirements

- Store passwords as BCrypt hashes. Public registration cannot grant the ADMIN role.
- Store application data in PostgreSQL and apply schema changes through Flyway migrations.
- Protect authenticated JSON API requests with Spring Security sessions and CSRF checks.
- Keep passwords and API keys in the local `.env` file, outside version control.
- Run the application with Java 17 and Docker Compose.

## 3. User roles

| Role | Access |
|---|---|
| `USER` | Study content, take quizzes, review progress, save words, use practice and games, manage their profile |
| `ADMIN` | Learner features plus learning-content management and administrator statistics |

The application has two roles. New registrations receive `USER`; administrator access is configured separately.

## 4. Architecture

```mermaid
flowchart LR
    Browser[React 18 interface] --> Web[Spring MVC and JSON API]
    Web --> Security[Spring Security]
    Web --> Services[Services and business rules]
    Services --> Repositories[Spring Data JPA]
    Repositories --> DB[(PostgreSQL 16)]
    Migrations[Flyway migrations] --> DB
    Services -. optional .-> OpenAI[OpenAI Responses API]
```

React pages are served as static resources by Spring Boot and call the server through JSON endpoints. Controllers accept requests, services apply learning rules, and Spring Data JPA repositories read and write PostgreSQL data. Flyway manages schema and seed-data changes. The AI tutor is optional and works only when `OPENAI_API_KEY` is configured.

## 5. Database ER diagram

The diagram shows the main learning and progress relationships. Supporting entities also store game state, daily activity, achievements, and placement-test questions.

```mermaid
erDiagram
    USER ||--o{ QUIZ_ATTEMPT : submits
    USER ||--o{ SAVED_WORD : saves
    USER ||--o{ WORD_REVIEW : reviews
    USER ||--o{ GRAMMAR_LESSON_PROGRESS : tracks
    USER ||--o{ DAILY_STUDY_ACTIVITY : records
    USER ||--|| GAME_STATE : has
    LESSON ||--o{ QUIZ : contains
    LESSON ||--o{ GRAMMAR_LESSON_PROGRESS : tracks
    QUIZ ||--o{ QUESTION : contains
    QUIZ ||--o{ QUIZ_ATTEMPT : receives
    QUIZ_ATTEMPT ||--o{ QUIZ_ATTEMPT_ANSWER : includes
    WORD ||--o{ SAVED_WORD : saved_as
    WORD ||--o{ WORD_REVIEW : reviewed_as
    GRAMMAR_LESSON ||--o{ GRAMMAR_LESSON_PROGRESS : tracks
    GRAMMAR_LESSON ||--o{ GRAMMAR_QUIZ_QUESTION : tests
```

`SAVED_WORD` connects learners to vocabulary they saved. `WORD_REVIEW` stores review status. `QUIZ_ATTEMPT` stores a completed attempt, while `QUIZ_ATTEMPT_ANSWER` stores answers to individual questions.

## 6. API documentation

After starting the application, open Swagger UI at `http://localhost:8080/swagger-ui.html`. The OpenAPI specification is available at `/v3/api-docs` and `/v3/api-docs.yaml`.

| API group | Main actions |
|---|---|
| `/api/auth` | Read CSRF token and register a learner |
| `/api/dashboard`, `/api/progress` | Dashboard, progress, and daily goal |
| `/api/vocabulary` | List vocabulary and save or unsave words |
| `/api/lessons`, `/api/learn/quizzes` | Lessons, quiz start, and answer submission |
| `/api/grammar`, `/api/review` | Grammar quizzes and vocabulary review |
| `/api/sentence-practice`, `/api/conversation` | Sentence and dialogue practice |
| `/api/placement`, `/api/leaderboard`, `/api/certificate` | Placement, leaderboard, and certificate eligibility |
| `/api/game`, `/api/profile` | Game and learner profile |
| `/api/admin/learning`, `/api/admin/dashboard` | Admin content management and statistics |

Protected requests require a signed-in session. Write requests require a CSRF token. Administrator endpoints check the `ADMIN` role. Swagger UI lists the full endpoint definitions and request/response schemas.

## 7. Automated test results

The latest confirmed successful run supplied by the project owner reported 12 tests passed, with 0 failures and 0 errors: 7 in `GameServiceTest` and 5 in `UserServiceTest`. Current sources and test sources compiled with Java 17, but a later test run in this workspace did not produce a Surefire result. See `TEST_REPORT_EN.md`. These unit tests are not full end-to-end coverage or a security audit.

## 8. Test accounts

Temporary account emails and passwords are provided separately in the private local account handoff. Passwords are read from `.env` and are excluded from the repository and source ZIP. Docker Compose can seed `learner01` through `learner10` when `QUADLINGO_DEMO_USERS_ENABLED=true`.

## 9. Setup and run

Requirements: Docker Desktop with Docker Compose. From the project directory, create `.env` from the example only if a local `.env` does not already exist, then replace every `REPLACE_...` placeholder with a private password of at least 12 characters.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose up --build
```

Open `http://localhost:8080`. PostgreSQL is available to pgAdmin at `localhost:5433`, database `quad`, username `postgres`, and the private `POSTGRES_PASSWORD` value from `.env`. The first build needs internet access to download Docker base images and Maven dependencies.

Stop the services with `docker compose down`. To remove the database volume and its saved data, use `docker compose down -v`.

### Environment variables

| Variable | Purpose |
|---|---|
| `POSTGRES_PASSWORD` | Private PostgreSQL password, at least 12 characters |
| `QUADLINGO_ADMIN_EMAIL`, `QUADLINGO_ADMIN_PASSWORD` | Bootstrap administrator account; password must be at least 12 characters |
| `QUADLINGO_DEMO_USERS_ENABLED` | Seed demo learners (`true` or `false`) |
| `QUADLINGO_DEMO_USERS_PASSWORD` | Shared password for demo learners, required when seeding is enabled |
| `OPENAI_API_KEY` | Optional AI tutor key |
| `OPENAI_MODEL` | AI model name; Compose default is `gpt-4.1-mini` |

Never commit `.env`. The `.env.example` file contains placeholders, not working credentials. AI features are unavailable without an OpenAI key; other learning features do not require it.

### Run tests locally

With Java 17 installed, run in Windows PowerShell:

```powershell
java -version
.\mvnw.cmd test
```

## 10. Team contributions

The available repository history identifies `Makpal` as a commit author, but it does not establish each team member's exact feature contribution. Fill the table with the real project roster and evidence from work records; do not infer or invent names.

| Team member | Work completed | Evidence (files, commits, or section) |
|---|---|---|
| Makpal Ruskulbek | ______________________________ | ______________________________ |
| Team member 2 | ______________________________ | ______________________________ |
| Team member 3 | ______________________________ | ______________________________ |
| Team member 4 | ______________________________ | ______________________________ |

## 11. Known limitations and next steps

- React 18 runtime scripts are loaded from `unpkg`, so the browser needs internet access.
- AI features send learner prompts to the OpenAI Responses API when used.
- Current automated tests cover only part of service behavior; browser end-to-end tests are not included in this report.
- Before the defense, verify the actual team contributions and demonstrate the application with both roles.

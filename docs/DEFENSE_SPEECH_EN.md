# QuadLingo Defense Speech (6–8 minutes)

## 1. Introduction — about 40 seconds

Good afternoon. My diploma project is called QuadLingo. It is a web application designed to teach Kazakh to English-speaking learners. Its purpose is to bring the main parts of language learning together: vocabulary, lessons, practice, quizzes, review, and progress tracking.

## 2. Problem and solution — about 50 seconds

When vocabulary, grammar explanations, quizzes, and progress records are spread across different places, learning can become inconsistent. QuadLingo connects these steps in one learning platform. The interface is in English because the intended users are English speakers. Each new word is shown in Kazakh, with its English translation and example sentences.

## 3. Users and features — about 1 minute

The system has two roles: USER and ADMIN. A USER can study lessons, learn Kazakh vocabulary, take quizzes, and track personal progress. An ADMIN can manage learning content and view administrator statistics. New registrations receive the USER role on the server, so a learner cannot give themselves administrator access through the registration form.

The application includes vocabulary and saved words, grammar lectures with end-of-lesson quizzes, a placement test, sentence building, conversation scenarios, review cards, daily goals, and study streaks. The game section uses points and a lives system. The certificate page shows course completion progress. The AI tutor is optional and works when an OpenAI API key is configured.

## 4. Technical architecture — about 1 minute

The frontend uses React 18. The backend uses Java 17 and Spring Boot 3.4.4. React requests data from the server through JSON APIs. Spring Security manages authentication, sessions, roles, and CSRF protection. Service classes apply business rules, while Spring Data JPA connects the application to the database. The database is PostgreSQL 16, and Flyway migrations maintain its schema. Docker Compose can start the application and database together.

## 5. Database and API — about 50 seconds

The main database entities include users, lessons, quizzes, questions, quiz attempts, vocabulary words, and grammar lessons. When a learner completes a quiz, `QuizAttempt` stores the result and `QuizAttemptAnswer` stores the answer to each question. `SavedWord` stores personal vocabulary, `WordReview` stores review state, and `GrammarLessonProgress` records grammar progress. The report includes the ER diagram.

The API groups cover authentication, dashboard and progress, vocabulary, lessons and quizzes, grammar and review, practice, profile, games, and administrator functions. Swagger UI shows the endpoint definitions and request and response formats.

## 6. Testing and security — about 50 seconds

The latest confirmed test result available for this project reported 12 unit tests passed: 7 in `GameServiceTest` and 5 in `UserServiceTest`, with no failures or errors. These tests cover part of the game rules and user service. Full browser and end-to-end test coverage is still future work.

Passwords are stored as BCrypt hashes. Administrator and demo learner passwords are read from the private `.env` file and are not included in the source ZIP. The AI key is also configured outside the source code. The main learning features work without the AI tutor.

## 7. Live demonstration — about 1 minute

For the demonstration, I will first sign in as a USER and open the vocabulary page to show a Kazakh word with its English translation. Then I will open a lesson and quiz and show how answers and results are presented. Next, I will open the progress page. Finally, I will sign in as an ADMIN to show the learning-content management page and the Swagger API documentation. Before the defense, I will confirm that Docker Compose and the required ports are available.

## 8. Conclusion — about 30 seconds

In conclusion, QuadLingo gives English-speaking learners one place to study Kazakh vocabulary and grammar, practice, test their knowledge, and track progress. Future work includes more browser-based tests, improved learning analytics, and a verified contribution record for each team member. Thank you for listening. I am ready to answer your questions.

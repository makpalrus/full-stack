package org.example.quadlingo.controller;

import org.example.quadlingo.Lesson;
import org.example.quadlingo.Quiz;
import org.example.quadlingo.service.LessonService;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@SecurityRequirement(name = "sessionCookie")
public class LessonsApiController {
    private final LessonService lessons;
    private final UserService users;

    public LessonsApiController(LessonService lessons, UserService users) {
        this.lessons = lessons;
        this.users = users;
    }

    @GetMapping
    public List<LessonCard> list() {
        if (users.getCurrentUser() == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (users.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return lessons.getAllLessons().stream().map(LessonCard::from).toList();
    }

    public record LessonCard(Integer id, String title, String description, String content,
                             List<QuizCard> quizzes) {
        static LessonCard from(Lesson lesson) {
            List<QuizCard> quizzes = lesson.getQuizzes() == null ? List.of()
                    : lesson.getQuizzes().stream().map(QuizCard::from).toList();
            return new LessonCard(lesson.getId(), lesson.getTitle(), lesson.getDescription(), lesson.getContent(), quizzes);
        }
    }

    public record QuizCard(Integer id, String title) {
        static QuizCard from(Quiz quiz) { return new QuizCard(quiz.getId(), quiz.getTitle()); }
    }
}

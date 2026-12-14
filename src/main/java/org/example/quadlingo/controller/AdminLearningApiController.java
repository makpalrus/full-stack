package org.example.quadlingo.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.example.quadlingo.*;
import org.example.quadlingo.repository.LessonRepository;
import org.example.quadlingo.repository.QuestionRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.service.LessonService;
import org.example.quadlingo.service.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/admin/learning")
@SecurityRequirement(name = "sessionCookie")
public class AdminLearningApiController {
    private final UserService users;
    private final LessonService lessons;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;

    public AdminLearningApiController(UserService users, LessonService lessons, LessonRepository lessonRepository,
                                      QuizRepository quizRepository, QuestionRepository questionRepository) {
        this.users = users; this.lessons = lessons; this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository; this.questionRepository = questionRepository;
    }

    @GetMapping
    public Object list(HttpServletRequest request) {
        admin();
        List<Map<String,Object>> rows = lessons.getAllLessons().stream().map(lesson -> {
            List<Map<String,Object>> quizRows = lesson.getQuizzes() == null ? List.of() : lesson.getQuizzes().stream()
                    .map(quiz -> Map.<String,Object>of("id",quiz.getId(),"title",quiz.getTitle(),
                            "questionCount",questionRepository.findByQuizOrderByIdAsc(quiz).size())).toList();
            return Map.<String,Object>of("id",lesson.getId(),"title",lesson.getTitle(),"description",lesson.getDescription(),"content",lesson.getContent(),"quizzes",quizRows);
        }).toList();
        return Map.of("lessons",rows,"csrfToken",csrf(request));
    }

    @PostMapping("/lessons")
    @SecurityRequirement(name = "csrfToken")
    public Object createLesson(@RequestBody LessonRequest body, HttpServletRequest request) {
        admin(); validateLesson(body); lessons.addLesson(body.title().trim(),body.description().trim(),body.content().trim()); return list(request);
    }

    @PutMapping("/lessons/{id}")
    @SecurityRequirement(name = "csrfToken")
    public Object updateLesson(@PathVariable Integer id,@RequestBody LessonRequest body,HttpServletRequest request) {
        admin(); validateLesson(body);
        if(lessonRepository.findById(id).isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Lesson not found.");
        lessons.updateLesson(id,body.title().trim(),body.description().trim(),body.content().trim()); return list(request);
    }

    @DeleteMapping("/lessons/{id}")
    @SecurityRequirement(name = "csrfToken")
    public Object deleteLesson(@PathVariable Integer id,HttpServletRequest request) {
        admin();
        if(!lessonRepository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Lesson not found.");
        try { lessons.deleteLesson(id); }
        catch(DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"This lesson has learning history and cannot be deleted.");}
        return list(request);
    }

    @GetMapping("/quizzes/{id}")
    public Object quiz(@PathVariable Integer id,HttpServletRequest request) {
        admin(); Quiz quiz=quizRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Quiz not found."));
        return Map.of("id",quiz.getId(),"lessonId",quiz.getLesson().getId(),"title",quiz.getTitle(),
                "questions",questionRepository.findByQuizOrderByIdAsc(quiz).stream().map(this::questionView).toList(),"csrfToken",csrf(request));
    }

    @PostMapping("/lessons/{lessonId}/quizzes")
    @SecurityRequirement(name = "csrfToken")
    public Object createQuiz(@PathVariable Integer lessonId,@RequestBody QuizRequest body,HttpServletRequest request) {
        admin(); Lesson lesson=lessonRepository.findById(lessonId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Lesson not found."));
        validateQuiz(body);
        Quiz quiz=new Quiz(body.title().trim(),lesson);
        List<Question> questions=body.questions().stream().map(q->new Question(q.text().trim(),q.option1().trim(),q.option2().trim(),q.option3().trim(),q.option4().trim(),q.correctOption(),quiz)).toList();
        quiz.setQuestions(new ArrayList<>(questions)); quizRepository.save(quiz); return list(request);
    }

    @PutMapping("/quizzes/{id}")
    @SecurityRequirement(name = "csrfToken")
    public Object updateQuiz(@PathVariable Integer id,@RequestBody QuizRequest body,HttpServletRequest request) {
        admin(); validateQuiz(body); Quiz quiz=quizRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Quiz not found."));
        Map<Integer,Question> existing=new HashMap<>(); questionRepository.findByQuizOrderByIdAsc(quiz).forEach(q->existing.put(q.getId(),q));
        Set<Integer> retained=new HashSet<>(); List<Question> updated=new ArrayList<>();
        for(QuestionRequest input:body.questions()){
            Question question;
            if(input.id()==null){ question=new Question(); question.setQuiz(quiz); }
            else { question=existing.get(input.id()); if(question==null||!retained.add(input.id()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Question does not belong to this quiz or appears twice."); }
            question.setText(input.text().trim()); question.setOption1(input.option1().trim()); question.setOption2(input.option2().trim());
            question.setOption3(input.option3().trim()); question.setOption4(input.option4().trim()); question.setCorrectOption(input.correctOption()); question.setQuiz(quiz); updated.add(question);
        }
        quiz.setTitle(body.title().trim()); quizRepository.save(quiz); questionRepository.saveAll(updated);
        existing.values().stream().filter(question -> !retained.contains(question.getId())).forEach(questionRepository::delete);
        return list(request);
    }

    @DeleteMapping("/quizzes/{id}")
    @SecurityRequirement(name = "csrfToken")
    public Object deleteQuiz(@PathVariable Integer id,HttpServletRequest request) {
        admin(); if(!quizRepository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Quiz not found.");
        try { quizRepository.deleteById(id); }
        catch(DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"This quiz has learner attempts and cannot be deleted.");}
        return list(request);
    }

    private Map<String,Object> questionView(Question q){return Map.of("id",q.getId(),"text",q.getText(),"option1",q.getOption1(),"option2",q.getOption2(),"option3",q.getOption3(),"option4",q.getOption4(),"correctOption",q.getCorrectOption());}
    private void validateLesson(LessonRequest b){if(b==null||blank(b.title())||blank(b.description())||blank(b.content()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Title, description, and lesson content are required.");}
    private void validateQuiz(QuizRequest b){if(b==null||blank(b.title())||b.questions()==null||b.questions().isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A quiz needs a title and at least one question.");for(QuestionRequest q:b.questions())if(q==null||blank(q.text())||blank(q.option1())||blank(q.option2())||blank(q.option3())||blank(q.option4())||q.correctOption()==null||q.correctOption()<1||q.correctOption()>4)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete each question and choose a correct option from 1 to 4.");}
    private boolean blank(String value){return value==null||value.isBlank();}
    private String csrf(HttpServletRequest request){CsrfToken t=(CsrfToken)request.getAttribute(CsrfToken.class.getName());return t==null?"":t.getToken();}
    private void admin(){User u=users.getCurrentUser();if(u==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);if(!users.isAdmin())throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
    public record LessonRequest(String title,String description,String content){}
    public record QuizRequest(String title,List<QuestionRequest> questions){}
    public record QuestionRequest(Integer id,String text,String option1,String option2,String option3,String option4,Integer correctOption){}
}

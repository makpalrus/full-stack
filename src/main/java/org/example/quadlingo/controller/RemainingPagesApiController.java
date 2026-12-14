package org.example.quadlingo.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.quadlingo.*;
import org.example.quadlingo.repository.*;
import org.example.quadlingo.service.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@RestController
@SecurityRequirement(name = "sessionCookie")
public class RemainingPagesApiController {
    private final UserService users;
    private final GrammarLessonRepository grammarLessons;
    private final GrammarLearningService grammar;
    private final LearningService learning;
    private final TutorService tutor;
    private final GameService games;
    private final AchievementService achievements;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final WordRepository wordRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attempts;

    public RemainingPagesApiController(UserService users, GrammarLessonRepository grammarLessons,
            GrammarLearningService grammar, LearningService learning, TutorService tutor, GameService games,
            AchievementService achievements, UserRepository userRepository, LessonRepository lessonRepository,
            WordRepository wordRepository, QuizRepository quizRepository, QuizAttemptRepository attempts) {
        this.users = users; this.grammarLessons = grammarLessons; this.grammar = grammar;
        this.learning = learning; this.tutor = tutor; this.games = games; this.achievements = achievements;
        this.userRepository = userRepository; this.lessonRepository = lessonRepository;
        this.wordRepository = wordRepository; this.quizRepository = quizRepository; this.attempts = attempts;
    }

    @GetMapping("/api/grammar")
    public Object grammarList(HttpServletRequest request) {
        User user = learner();
        List<GrammarLesson> list = grammarLessons.findAllByOrderByLessonOrderAsc();
        Map<Long, GrammarLessonProgress> progress = grammar.getProgressByLesson(user);
        return Map.of("lessons", list.stream().map(l -> Map.of("id", l.getId(), "order", l.getLessonOrder(), "level", l.getLevel(),
                "title", l.getTitle(), "point", l.getGrammarPoint(), "completed", progress.containsKey(l.getId()) && progress.get(l.getId()).isCompleted(),
                "bestScore", progress.containsKey(l.getId()) ? progress.get(l.getId()).getBestScore() : 0)).toList(),
                "completed", progress.values().stream().filter(GrammarLessonProgress::isCompleted).count(), "csrfToken", csrf(request));
    }

    @GetMapping("/api/grammar/{id}")
    public Object grammarLesson(@PathVariable Long id, HttpServletRequest request) {
        learner(); GrammarLesson lesson = grammarLessons.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<GrammarLesson> all = grammarLessons.findAllByOrderByLessonOrderAsc(); int index = all.indexOf(lesson);
        GrammarLessonProgress p = grammar.getProgressByLesson(users.getCurrentUser()).get(id);
        return Map.of("lesson", Map.of("id", lesson.getId(), "order", lesson.getLessonOrder(), "level", lesson.getLevel(), "title", lesson.getTitle(),
                "point", lesson.getGrammarPoint(), "explanation", lesson.getExplanation(), "lecture", lesson.getLectureContent(),
                "exampleKazakh", lesson.getExampleKazakh(), "exampleEnglish", lesson.getExampleEnglish()),
                "questions", grammar.getQuestions(lesson).stream().map(q -> Map.of("id", q.getId(), "prompt", q.getPrompt(), "options", List.of(q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4()), "explanation", q.getExplanation())).toList(),
                "previousId", index > 0 ? all.get(index - 1).getId() : 0L, "nextId", index + 1 < all.size() ? all.get(index + 1).getId() : 0L,
                "bestScore", p == null ? 0 : p.getBestScore(), "completed", p != null && p.isCompleted(), "csrfToken", csrf(request));
    }

    @PostMapping("/api/grammar/{id}/quiz")
    @SecurityRequirement(name = "csrfToken")
    public Object grammarQuiz(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        User user = learner(); GrammarLesson lesson = grammarLessons.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var result = grammar.submitQuiz(user, lesson, body);
        GrammarLessonProgress progress = grammar.getProgressByLesson(user).get(id);
        return Map.of("score", result.score(), "total", result.total(), "passed", result.passed(), "answers", result.answers(),
                "bestScore", progress.getBestScore(), "completed", progress.isCompleted(), "csrfToken", csrf(request));
    }

    @GetMapping("/api/review")
    public Object review(HttpServletRequest request) {
        User user = learner();
        return Map.of("cards", learning.getDueReviews(user).stream().map(r -> Map.of("id", r.getId(), "kazakh", r.getWord().getKazakh(), "english", r.getWord().getEnglish(),
                "exampleKazakh", r.getWord().getExampleKazakh(), "exampleEnglish", r.getWord().getExampleEnglish())).toList(), "csrfToken", csrf(request));
    }

    @PostMapping("/api/review/{id}/answer")
    @SecurityRequirement(name = "csrfToken")
    public Object reviewAnswer(@PathVariable Long id, @RequestBody RememberRequest body, HttpServletRequest request) {
        try { learning.answerReview(learner(), id, body.remembered()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); }
        return review(request);
    }

    @GetMapping("/api/conversation")
    public Object conversation(HttpSession session, HttpServletRequest request) {
        learner(); return Map.of("scenario", Objects.toString(session.getAttribute("dialogueScenario"), "shop"), "turns", turns(session), "csrfToken", csrf(request));
    }

    @PostMapping("/api/conversation/reply")
    @SecurityRequirement(name = "csrfToken")
    public Object conversationReply(@RequestBody ConversationRequest body, HttpSession session, HttpServletRequest request) {
        learner(); String scenario = body.scenario() == null ? "shop" : body.scenario();
        List<DialogueTurn> history = turns(session); String oldScenario = (String) session.getAttribute("dialogueScenario");
        if (oldScenario != null && !oldScenario.equals(scenario)) history.clear();
        try {
            String answer = tutor.practice(scenario, body.message(), List.copyOf(history));
            history.add(new DialogueTurn("You", body.message().trim())); history.add(new DialogueTurn("Tutor", answer));
            if (history.size() > 12) history.subList(0, history.size() - 12).clear();
            session.setAttribute("dialogueScenario", scenario); session.setAttribute("dialogueTurns", history);
            return Map.of("scenario", scenario, "turns", history, "csrfToken", csrf(request));
        } catch (IllegalArgumentException | IllegalStateException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }

    @PostMapping("/api/conversation/scenario")
    @SecurityRequirement(name = "csrfToken")
    public Object chooseScenario(@RequestBody ConversationRequest body, HttpSession session, HttpServletRequest request) {
        learner(); session.setAttribute("dialogueScenario", body.scenario()); session.removeAttribute("dialogueTurns");
        return conversation(session, request);
    }

    @PostMapping("/api/conversation/reset")
    @SecurityRequirement(name = "csrfToken")
    public Object resetConversation(HttpSession session, HttpServletRequest request) {
        learner(); session.removeAttribute("dialogueTurns"); session.removeAttribute("dialogueScenario"); return conversation(session, request);
    }

    @GetMapping("/api/game")
    public Object game(HttpServletRequest request) { return gameState(request, null); }

    @PostMapping("/api/game/start")
    @SecurityRequirement(name = "csrfToken")
    public Object startGame(@RequestBody DifficultyRequest body, HttpServletRequest request) {
        User user = learner();
        if (!games.canPlayGame(user)) return gameState(request, null);
        games.startRound(user, body.difficulty());
        return gameState(request, games.getRandomWord(body.difficulty()));
    }

    @PostMapping("/api/game/answer")
    @SecurityRequirement(name = "csrfToken")
    public Object gameAnswer(@RequestBody GameAnswerRequest body, HttpServletRequest request) {
        User user = learner(); boolean correct = games.checkAnswer(user, body.wordId(), body.answer());
        GameState state = games.getGameState(user); Word next = games.isGameOver(state) || state.getLives() <= 0 ? null : games.getRandomWord(state.getCurrentDifficulty());
        Map<String,Object> response = new LinkedHashMap<>(); response.put("correct", correct); response.put("gameOver", games.isGameOver(state));
        response.put("state", stateMap(state)); response.put("word", wordMap(next)); response.put("canPlay", games.canPlayGame(user));
        response.put("remainingSeconds", games.getRemainingSeconds(user)); response.put("csrfToken", csrf(request)); return response;
    }

    @GetMapping("/api/game/coins")
    public Object coinGame(HttpServletRequest request) {
        User user = learner(); GameState state = games.getGameState(user); LocalDate today = LocalDate.now(ZoneId.of("Asia/Qyzylorda"));
        int used = today.equals(state.getLastCoinGameRewardDate()) ? state.getCoinGameRewardCount() : 0;
        return Map.of("state", stateMap(state), "rewardsRemaining", Math.max(0,3-used), "canEarn", state.getLives()<3 && used<3, "csrfToken", csrf(request));
    }

    @PostMapping("/api/game/coins/reward")
    @SecurityRequirement(name = "csrfToken")
    public Object coinReward(@RequestBody CoinRequest body, HttpServletRequest request) {
        int restored = games.claimCoinGameReward(learner(), body.coinsCollected());
        return Map.of("restored", restored, "message", "You restored " + restored + (restored == 1 ? " heart." : " hearts."), "csrfToken", csrf(request));
    }

    @GetMapping("/api/profile")
    public Object profile(HttpServletRequest request) {
        User user = learner(); GameState state = games.getGameState(user); achievements.generateDailyAchievements(); achievements.initializeUserProgress(user);
        return Map.of("name", user.getName(), "email", user.getEmail(), "lives", state.getLives(), "score", state.getScore(), "quizzesCompleted", state.getQuizzesCompleted(),
                "achievements", achievements.getUserProgress(user).stream().map(p -> Map.of("title",p.getAchievement().getTitle(),"progress",p.getProgress(),"target",p.getAchievement().getTarget(),"completed",p.isCompleted())).toList(), "csrfToken", csrf(request));
    }

    @PutMapping("/api/profile")
    @SecurityRequirement(name = "csrfToken")
    public Object updateProfile(@RequestBody ProfileRequest body, HttpServletRequest request) {
        if (body == null || body.name() == null || body.name().isBlank() || body.email() == null || body.email().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and email are required.");
        try { users.updateUser(body.name(), body.email()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        return profile(request);
    }

    @DeleteMapping("/api/profile")
    @SecurityRequirement(name = "csrfToken")
    public Map<String,String> deleteProfile(HttpSession session) { learner(); users.deleteUser(); session.invalidate(); return Map.of("redirect", "/"); }

    @GetMapping("/api/admin/dashboard")
    public Object adminDashboard(HttpServletRequest request) {
        User admin = admin();
        return Map.ofEntries(Map.entry("name",admin.getName()), Map.entry("email",admin.getEmail()),
                Map.entry("userCount",userRepository.count()), Map.entry("lessonCount",lessonRepository.count()),
                Map.entry("wordCount",wordRepository.count()), Map.entry("quizCount",quizRepository.count()),
                Map.entry("completedAttempts",attempts.countByCompletedAtIsNotNull()),
                Map.entry("accuracy",Math.round(attempts.averageCompletedAccuracy())),
                Map.entry("popularLessons",attempts.findPopularLessons(PageRequest.of(0,5)).stream().map(row -> Map.of("title",row[0],"count",row[1])).toList()),
                Map.entry("words",wordRepository.findAll().stream().map(this::adminWord).toList()), Map.entry("csrfToken",csrf(request)));
    }

    @PostMapping("/api/admin/words")
    @SecurityRequirement(name = "csrfToken")
    public Object addAdminWord(@RequestBody AdminWordRequest body, HttpServletRequest request) {
        admin();
        if (body == null || body.kazakh() == null || body.english() == null || body.topic() == null || body.difficulty() == null || body.cefrLevel() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete the required word fields.");
        String level = body.difficulty().toUpperCase(Locale.ROOT), cefr = body.cefrLevel().toUpperCase(Locale.ROOT);
        if (body.kazakh().isBlank() || body.english().isBlank() || body.topic().isBlank() || !Set.of("EASY","MEDIUM","HARD").contains(level) || !Set.of("A1","A2","B1","B2","C1").contains(cefr)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Check the word fields.");
        Word word = new Word(); word.setKazakh(body.kazakh().trim()); word.setEnglish(body.english().trim()); word.setDifficulty(level); word.setCefrLevel(cefr); word.setTopic(body.topic().trim()); word.setExampleKazakh(Objects.toString(body.exampleKazakh(),"")); word.setExampleEnglish(Objects.toString(body.exampleEnglish(),"")); wordRepository.save(word); return adminDashboard(request);
    }

    @DeleteMapping("/api/admin/words/{id}")
    @SecurityRequirement(name = "csrfToken")
    public Object deleteAdminWord(@PathVariable Long id, HttpServletRequest request) { admin(); if(wordRepository.existsById(id)) wordRepository.deleteById(id); return adminDashboard(request); }

    private Object gameState(HttpServletRequest request, Word word) { User user=learner(); GameState s=games.getGameState(user); return Map.of("state",stateMap(s),"canPlay",games.canPlayGame(user),"remainingSeconds",games.getRemainingSeconds(user),"word",wordMap(word),"csrfToken",csrf(request)); }
    private Map<String,Object> stateMap(GameState s) { return Map.of("lives",s.getLives(),"score",s.getScore(),"questionsAnswered",s.getQuestionsAnswered(),"difficulty",s.getCurrentDifficulty()); }
    private Object wordMap(Word w) { return w == null ? Map.of() : Map.of("id",w.getId(),"kazakh",w.getKazakh(),"english",w.getEnglish()); }
    private Object adminWord(Word w) { return Map.of("id",w.getId(),"kazakh",w.getKazakh(),"english",w.getEnglish(),"difficulty",w.getDifficulty(),"cefrLevel",w.getCefrLevel(),"topic",w.getTopic()); }
    private String csrf(HttpServletRequest request) { CsrfToken t=(CsrfToken)request.getAttribute(CsrfToken.class.getName()); return t==null?"":t.getToken(); }
    private User learner() { User u=users.getCurrentUser(); if(u==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED); if(users.isAdmin())throw new ResponseStatusException(HttpStatus.FORBIDDEN); return u; }
    private User admin() { User u=users.getCurrentUser(); if(u==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED); if(!users.isAdmin())throw new ResponseStatusException(HttpStatus.FORBIDDEN); return u; }
    @SuppressWarnings("unchecked") private List<DialogueTurn> turns(HttpSession s) { Object t=s.getAttribute("dialogueTurns"); return t instanceof List<?> ? new ArrayList<>((List<DialogueTurn>)t) : new ArrayList<>(); }
    public record RememberRequest(boolean remembered) { }
    public record ConversationRequest(String scenario,String message) { }
    public record DifficultyRequest(String difficulty) { }
    public record GameAnswerRequest(Long wordId,String answer) { }
    public record CoinRequest(int coinsCollected) { }
    public record ProfileRequest(String name,String email) { }
    public record AdminWordRequest(String kazakh,String english,String difficulty,String cefrLevel,String topic,String exampleKazakh,String exampleEnglish) { }
}

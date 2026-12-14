package org.example.quadlingo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.quadlingo.SavedWord;
import org.example.quadlingo.User;
import org.example.quadlingo.Word;
import org.example.quadlingo.repository.SavedWordRepository;
import org.example.quadlingo.repository.WordRepository;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.web.csrf.CsrfToken;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vocabulary")
@SecurityRequirement(name = "sessionCookie")
public class VocabularyApiController {
    private final WordRepository words;
    private final SavedWordRepository savedWords;
    private final UserService users;

    public VocabularyApiController(WordRepository words, SavedWordRepository savedWords, UserService users) {
        this.words = words;
        this.savedWords = savedWords;
        this.users = users;
    }

    @GetMapping
    public VocabularyResponse list(@RequestParam(required = false) String level,
                                   @RequestParam(required = false) String topic,
                                   @RequestParam(required = false) String q,
                                   @RequestParam(defaultValue = "false") boolean savedOnly,
                                   HttpServletRequest request) {
        User user = requireLearner();
        String selectedLevel = level != null && Set.of("A1", "A2", "B1", "B2", "C1").contains(level) ? level : null;
        String selectedTopic = topic == null || topic.isBlank() ? null : topic.trim();
        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        var saved = savedWords.findByUserId(user.getId());
        Set<Long> savedIds = saved.stream().map(item -> item.getWord().getId()).collect(Collectors.toSet());
        List<Word> source = savedOnly ? saved.stream().map(SavedWord::getWord).toList()
                : words.findVocabulary(selectedLevel, selectedTopic);
        List<VocabularyResponse.WordCard> cards = source.stream()
                .filter(word -> selectedLevel == null || selectedLevel.equals(word.getCefrLevel()))
                .filter(word -> selectedTopic == null || selectedTopic.equals(word.getTopic()))
                .filter(word -> query.isEmpty() || word.getKazakh().toLowerCase(Locale.ROOT).contains(query)
                        || word.getEnglish().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(Word::getCefrLevel).thenComparing(Word::getTopic).thenComparing(Word::getKazakh))
                .map(word -> new VocabularyResponse.WordCard(word.getId(), word.getKazakh(), word.getEnglish(),
                        word.getCefrLevel(), word.getTopic(), word.getExampleKazakh(), word.getExampleEnglish(),
                        savedIds.contains(word.getId())))
                .toList();
        List<Word> allWords = words.findAll();
        List<String> levels = allWords.stream().map(Word::getCefrLevel).distinct().sorted().toList();
        List<String> topics = allWords.stream().map(Word::getTopic).distinct().sorted().toList();
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        String learnerLevel = user.getRecommendedLevel() == null ? "A1" : user.getRecommendedLevel();
        return new VocabularyResponse(user.getName(), learnerLevel, cards, levels, topics, selectedLevel,
                selectedTopic, q == null ? "" : q, savedOnly, csrf == null ? "" : csrf.getToken());
    }

    @PostMapping("/{wordId}/saved")
    @SecurityRequirement(name = "csrfToken")
    public VocabularyResponse.SaveResult toggleSaved(@PathVariable Long wordId) {
        User user = requireLearner();
        if (!words.existsById(wordId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Word not found");
        var current = savedWords.findByUser_IdAndWord_Id(user.getId(), wordId);
        if (current.isPresent()) {
            savedWords.delete(current.get());
            return new VocabularyResponse.SaveResult(wordId, false);
        }
        Word word = words.findById(wordId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        SavedWord saved = new SavedWord();
        saved.setUser(user);
        saved.setWord(word);
        savedWords.save(saved);
        return new VocabularyResponse.SaveResult(wordId, true);
    }

    private User requireLearner() {
        User user = users.getCurrentUser();
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (users.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    public record VocabularyResponse(String learnerName, String level, List<WordCard> words, List<String> levels, List<String> topics,
                                     String selectedLevel, String selectedTopic, String query,
                                     boolean savedOnly, String csrfToken) {
        public record WordCard(Long id, String kazakh, String english, String level, String topic,
                               String exampleKazakh, String exampleEnglish, boolean saved) { }
        public record SaveResult(Long wordId, boolean saved) { }
    }
}

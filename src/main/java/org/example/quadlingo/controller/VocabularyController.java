package org.example.quadlingo.controller;

import org.example.quadlingo.SavedWord;
import org.example.quadlingo.User;
import org.example.quadlingo.Word;
import org.example.quadlingo.repository.SavedWordRepository;
import org.example.quadlingo.repository.WordRepository;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class VocabularyController {
    private final WordRepository words;
    private final SavedWordRepository savedWords;
    private final UserService users;

    public VocabularyController(WordRepository words, SavedWordRepository savedWords, UserService users) {
        this.words = words;
        this.savedWords = savedWords;
        this.users = users;
    }

    @GetMapping("/vocabulary")
    public String vocabulary() {
        User user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        if (users.isAdmin()) return "redirect:/admin/profile";
        return "forward:/react/vocabulary.html";
    }

    @PostMapping("/vocabulary/save")
    public String toggleSavedWord(@RequestParam Long wordId, @RequestParam(defaultValue = "/vocabulary") String returnTo) {
        User user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        if (returnTo == null || !returnTo.startsWith("/vocabulary")) returnTo = "/vocabulary";
        var existing = savedWords.findByUser_IdAndWord_Id(user.getId(), wordId);
        if (existing.isPresent()) savedWords.delete(existing.get());
        else words.findById(wordId).ifPresent(word -> {
            SavedWord saved = new SavedWord();
            saved.setUser(user);
            saved.setWord(word);
            savedWords.save(saved);
        });
        return "redirect:" + returnTo;
    }
}

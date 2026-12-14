package org.example.quadlingo.service;

import org.example.quadlingo.PlacementQuestion;
import org.example.quadlingo.User;
import org.example.quadlingo.repository.PlacementQuestionRepository;
import org.example.quadlingo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PlacementTestService {
    private final PlacementQuestionRepository questions;
    private final UserRepository users;

    public PlacementTestService(PlacementQuestionRepository questions, UserRepository users) {
        this.questions = questions;
        this.users = users;
    }

    @Transactional
    public PlacementResult submit(Integer userId, Map<String, String> submittedAnswers) {
        List<PlacementQuestion> quiz = questions.findAllByOrderByQuestionOrderAsc();
        int score = 0;
        for (PlacementQuestion question : quiz) {
            String raw = submittedAnswers.get("answer_" + question.getId());
            int selected;
            try { selected = Integer.parseInt(raw); }
            catch (RuntimeException ignored) { selected = 0; }
            if (selected == question.getCorrectOption()) score++;
        }
        String level = score <= 4 ? "A1" : score <= 8 ? "A2" : score <= 12 ? "B1" : "B2";
        User user = users.findById(userId).orElseThrow();
        user.setRecommendedLevel(level);
        user.setPlacementScore(score);
        return new PlacementResult(score, quiz.size(), level);
    }
}

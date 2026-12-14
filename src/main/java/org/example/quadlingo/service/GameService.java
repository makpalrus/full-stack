package org.example.quadlingo.service;

import org.example.quadlingo.GameState;
import org.example.quadlingo.User;
import org.example.quadlingo.Word;
import org.example.quadlingo.repository.GameStateRepository;
import org.example.quadlingo.repository.WordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Service
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private GameStateRepository gameStateRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AchievementService achievementService;

    @Autowired
    private LearningService learningService;

    private static final int SCORE_PER_CORRECT_ANSWER = 10;
    private static final int COINS_REQUIRED_FOR_LIFE_REWARD = 12;
    private static final int DAILY_COIN_GAME_REWARD_LIMIT = 3;
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Qyzylorda");

    public int claimCoinGameReward(User user, int coinsCollected) {
        if (coinsCollected < COINS_REQUIRED_FOR_LIFE_REWARD) {
            throw new IllegalArgumentException("Collect all 12 coins to complete the game.");
        }

        GameState state = getGameState(user);
        LocalDate today = LocalDate.now(APP_ZONE);
        int rewardsUsedToday = today.equals(state.getLastCoinGameRewardDate())
                ? state.getCoinGameRewardCount() : 0;
        if (rewardsUsedToday >= DAILY_COIN_GAME_REWARD_LIMIT) {
            throw new IllegalStateException("You have used all 3 heart refills for today. Come back tomorrow.");
        }
        int restoredLives = Math.max(0, 3 - state.getLives());
        if (restoredLives == 0) {
            throw new IllegalStateException("Your lives are already full.");
        }

        state.setLives(3);
        state.setLastLifeLost(null);
        state.setLastCoinGameRewardDate(today);
        state.setCoinGameRewardCount(rewardsUsedToday + 1);
        gameStateRepository.save(state);
        return restoredLives;
    }

    public Word getRandomWord(String difficulty) {
        if (difficulty == null || !Set.of("EASY", "MEDIUM", "HARD").contains(difficulty.toUpperCase())) {
            throw new IllegalArgumentException("Choose Easy, Medium, or Hard difficulty.");
        }
        List<Word> words = wordRepository.findByDifficulty(difficulty.toUpperCase());
        if (words.isEmpty()) {
            throw new RuntimeException("No words available for difficulty: " + difficulty);
        }
        return words.get(new Random().nextInt(words.size()));
    }

    public void setCurrentDifficulty(User user, String difficulty) {
        if (difficulty == null || !Set.of("EASY", "MEDIUM", "HARD").contains(difficulty.toUpperCase())) {
            throw new IllegalArgumentException("Choose Easy, Medium, or Hard difficulty.");
        }
        GameState state = getGameState(user);
        state.setCurrentDifficulty(difficulty.toUpperCase());
        gameStateRepository.save(state);
    }

    public void startRound(User user, String difficulty) {
        if (difficulty == null || !Set.of("EASY", "MEDIUM", "HARD").contains(difficulty.toUpperCase())) {
            throw new IllegalArgumentException("Choose Easy, Medium, or Hard difficulty.");
        }
        GameState state = getGameState(user);
        if (state.getLives() <= 0) throw new IllegalStateException("You need at least one life to play.");
        state.setCurrentDifficulty(difficulty.toUpperCase());
        state.setQuestionsAnswered(0);
        gameStateRepository.save(state);
    }

    public GameState getGameState(User user) {
        GameState state = gameStateRepository.findByUser(user);
        if (state == null) {
            state = new GameState();
            state.setUser(user);
            state.setLives(3);
            state.setScore(0);
            state.setQuestionsAnswered(0);
            state.setCurrentDifficulty("EASY");
            gameStateRepository.save(state);
        }
        if (state.getCurrentDifficulty() == null || !Set.of("EASY", "MEDIUM", "HARD").contains(state.getCurrentDifficulty().toUpperCase())) {
            state.setCurrentDifficulty("EASY");
            gameStateRepository.save(state);
        }
        if (state.getLives() < 3 && state.getLastLifeLost() != null) {
            long minutesSinceLastLoss = ChronoUnit.MINUTES.between(state.getLastLifeLost(), LocalDateTime.now());
            if (minutesSinceLastLoss >= 5 && state.getLives() == 0) {
                state.setLives(1);
                state.setLastLifeLost(null);
                state.setQuestionsAnswered(0);
                gameStateRepository.save(state);
            }
        }
        return state;
    }

    public boolean checkAnswer(User user, Long wordId, String answer) {
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new RuntimeException("Word not found"));
        GameState state = getGameState(user);
        boolean isCorrect = word.getKazakh().equalsIgnoreCase(answer.trim());
        learningService.recordWordAnswer(user, word, isCorrect);
        if (!isCorrect) {
            state.setLives(Math.max(0, state.getLives() - 1));
            state.setLastLifeLost(LocalDateTime.now());
        } else {
            state.setScore(state.getScore() + SCORE_PER_CORRECT_ANSWER);

            if (!userService.isAdmin()) {
                achievementService.handleCorrectAnswer(user);
                achievementService.handleScoreEarned(user, SCORE_PER_CORRECT_ANSWER);
            }
        }
        state.setQuestionsAnswered(state.getQuestionsAnswered() + 1);
        gameStateRepository.save(state);
        return isCorrect;
    }

    public boolean checkQuizAnswer(User user, boolean isCorrect) {
        GameState state = getGameState(user);
        if (!isCorrect) {
            state.setLives(Math.max(0, state.getLives() - 1));
            state.setLastLifeLost(LocalDateTime.now());
        } else {
            state.setScore(state.getScore() + SCORE_PER_CORRECT_ANSWER);

            if (!userService.isAdmin()) {
                achievementService.handleCorrectAnswer(user);
                achievementService.handleScoreEarned(user, SCORE_PER_CORRECT_ANSWER);
            }
        }
        gameStateRepository.save(state);
        return isCorrect;
    }

    public void incrementQuizzesCompleted(User user) {
        GameState state = getGameState(user);
        if (state == null) {
            log.error("Cannot increment quizzes completed: game state is null for user {}", user.getEmail());
            return;
        }
        state.setQuizzesCompleted(state.getQuizzesCompleted() + 1);
        gameStateRepository.save(state);

        if (!userService.isAdmin()) {
            achievementService.handleQuizCompleted(user);
        }
    }

    public boolean isGameOver(GameState state) {
        return state.getLives() <= 0 || state.getQuestionsAnswered() >= 10;
    }

    public void resetGame(User user) {
        GameState state = getGameState(user);
        state.setLives(3);
        state.setLastLifeLost(null);
        state.setQuestionsAnswered(0);
        gameStateRepository.save(state);
    }

    public boolean canPlayGame(User user) {
        GameState state = getGameState(user);
        return state.getLives() > 0;
    }

    public long getRemainingSeconds(User user) {
        GameState state = getGameState(user);
        if (state.getLives() > 0 || state.getLastLifeLost() == null) {
            return 0;
        }
        long secondsSinceLastLoss = ChronoUnit.SECONDS.between(state.getLastLifeLost(), LocalDateTime.now());
        return Math.max(0, 5 * 60 - secondsSinceLastLoss);
    }
}

package org.example.quadlingo.service;

import org.example.quadlingo.GameState;
import org.example.quadlingo.User;
import org.example.quadlingo.Word;
import org.example.quadlingo.repository.GameStateRepository;
import org.example.quadlingo.repository.WordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameServiceTest {
    private GameService gameService;
    private WordRepository words;
    private GameStateRepository states;
    private UserService users;
    private AchievementService achievements;
    private LearningService learning;
    private User user;
    private GameState state;
    private Word word;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
        words = mock(WordRepository.class);
        states = mock(GameStateRepository.class);
        users = mock(UserService.class);
        achievements = mock(AchievementService.class);
        learning = mock(LearningService.class);
        ReflectionTestUtils.setField(gameService, "wordRepository", words);
        ReflectionTestUtils.setField(gameService, "gameStateRepository", states);
        ReflectionTestUtils.setField(gameService, "userService", users);
        ReflectionTestUtils.setField(gameService, "achievementService", achievements);
        ReflectionTestUtils.setField(gameService, "learningService", learning);
        user = new User("Student", "student@example.com", "hash", "USER");
        state = new GameState();
        state.setUser(user);
        state.setLives(3);
        state.setScore(0);
        state.setCurrentDifficulty("EASY");
        word = new Word();
        word.setKazakh("\u043a\u0456\u0442\u0430\u043f");
        word.setEnglish("book");
        when(states.findByUser(user)).thenReturn(state);
        when(words.findById(1L)).thenReturn(Optional.of(word));
        when(users.isAdmin()).thenReturn(false);
    }

    @Test
    void correctAnswerAddsScoreAndUpdatesProgress() {
        assertTrue(gameService.checkAnswer(user, 1L, "\u041a\u0406\u0422\u0410\u041f"));
        assertEquals(10, state.getScore());
        assertEquals(1, state.getQuestionsAnswered());
        verify(states).save(state);
        verify(achievements).handleCorrectAnswer(user);
        verify(achievements).handleScoreEarned(user, 10);
    }

    @Test
    void wrongAnswerRemovesLifeWithoutNegativeScore() {
        assertFalse(gameService.checkAnswer(user, 1L, "\u049b\u0430\u043b\u0430\u043c"));
        assertEquals(2, state.getLives());
        assertEquals(0, state.getScore());
        verify(states).save(state);
    }

    @Test
    void coinGameRewardRestoresOnlyMissingLivesAndRecordsDailyUse() {
        state.setLives(1);
        state.setLastLifeLost(java.time.LocalDateTime.now().minusMinutes(2));

        int restoredLives = gameService.claimCoinGameReward(user, 12);

        assertEquals(2, restoredLives);
        assertEquals(3, state.getLives());
        assertNull(state.getLastLifeLost());
        assertEquals(LocalDate.now(ZoneId.of("Asia/Qyzylorda")), state.getLastCoinGameRewardDate());
        assertEquals(1, state.getCoinGameRewardCount());
        verify(states).save(state);
    }

    @Test
    void coinGameRewardRejectsIncompleteGame() {
        assertThrows(IllegalArgumentException.class,
                () -> gameService.claimCoinGameReward(user, 11));

        verify(states, never()).save(any(GameState.class));
    }

    @Test
    void coinGameRewardRejectsWhenLivesAreAlreadyFull() {
        state.setLives(3);

        assertThrows(IllegalStateException.class,
                () -> gameService.claimCoinGameReward(user, 12));

        verify(states, never()).save(any(GameState.class));
    }

    @Test
    void coinGameRewardRejectsFourthDailyClaim() {
        state.setLives(1);
        state.setLastCoinGameRewardDate(LocalDate.now(ZoneId.of("Asia/Qyzylorda")));
        state.setCoinGameRewardCount(3);

        assertThrows(IllegalStateException.class,
                () -> gameService.claimCoinGameReward(user, 12));

        verify(states, never()).save(any(GameState.class));
    }

    @Test
    void gameEndsWhenLivesRunOutOrQuestionLimitIsReached() {
        state.setLives(0);
        state.setQuestionsAnswered(0);
        assertTrue(gameService.isGameOver(state));

        state.setLives(3);
        state.setQuestionsAnswered(10);
        assertTrue(gameService.isGameOver(state));

        state.setQuestionsAnswered(9);
        assertFalse(gameService.isGameOver(state));
    }
}

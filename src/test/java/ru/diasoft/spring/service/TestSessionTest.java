package ru.diasoft.spring.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.diasoft.spring.domain.Question;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestSessionTest {

    private TestSession testSession;

    @BeforeEach
    void setUp() {
        testSession = new TestSession();
    }

    @Test
    void startTest_shouldInitializeSession() {
        List<Question> questions = List.of(
                new Question("Q1?", List.of("A1", "A2"), 0),
                new Question("Q2?", List.of("B1", "B2"), 1)
        );

        testSession.startTest("John", "Doe", questions);

        assertTrue(testSession.isTestInProgress());
        assertEquals("John", testSession.getFirstName());
        assertEquals("Doe", testSession.getLastName());
        assertEquals(2, testSession.getTotalQuestions());
        assertEquals(1, testSession.getCurrentQuestionNumber());
    }

    @Test
    void answerQuestion_shouldIncrementCorrectCountWhenRight() {
        List<Question> questions = List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        );

        testSession.startTest("John", "Doe", questions);
        testSession.answerQuestion(0);

        assertEquals(1, testSession.getCorrectAnswersCount());
        assertFalse(testSession.isTestInProgress());
    }

    @Test
    void answerQuestion_shouldNotIncrementCorrectCountWhenWrong() {
        List<Question> questions = List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        );

        testSession.startTest("John", "Doe", questions);
        testSession.answerQuestion(1);

        assertEquals(0, testSession.getCorrectAnswersCount());
    }

    @Test
    void hasMoreQuestions_shouldReturnFalseWhenAllAnswered() {
        List<Question> questions = List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        );

        testSession.startTest("John", "Doe", questions);
        testSession.answerQuestion(0);

        assertFalse(testSession.hasMoreQuestions());
    }

    @Test
    void reset_shouldClearSession() {
        List<Question> questions = List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        );

        testSession.startTest("John", "Doe", questions);
        testSession.reset();

        assertFalse(testSession.isTestInProgress());
        assertEquals(0, testSession.getTotalQuestions());
    }
}

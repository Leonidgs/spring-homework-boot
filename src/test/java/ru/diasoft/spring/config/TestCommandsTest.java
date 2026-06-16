package ru.diasoft.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;
import ru.diasoft.spring.service.TestSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestCommandsTest {

    @Mock
    private QuestionDao questionDao;

    @Test
    void startTest_shouldReturnWelcomeAndFirstQuestion() {
        TestSession testSession = new TestSession();
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("What is 2+2?", List.of("3", "4", "5"), 1)
        ));

        TestCommands commands = new TestCommands(questionDao, testSession);
        String result = commands.startTest("John", "Doe");

        assertTrue(result.contains("Welcome, John Doe"));
        assertTrue(result.contains("What is 2+2?"));
        assertTrue(result.contains("1. 3"));
        assertTrue(result.contains("2. 4"));
        assertTrue(testSession.isTestInProgress());
    }

    @Test
    void answer_shouldReturnNextQuestion() {
        TestSession testSession = new TestSession();
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0),
                new Question("Q2?", List.of("B1", "B2"), 1)
        ));

        TestCommands commands = new TestCommands(questionDao, testSession);
        commands.startTest("John", "Doe");

        String result = commands.answer(1);

        assertTrue(result.contains("Question 2 of 2"));
        assertTrue(result.contains("Q2?"));
    }

    @Test
    void answer_shouldCompleteTestWhenLastQuestion() {
        TestSession testSession = new TestSession();
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));

        TestCommands commands = new TestCommands(questionDao, testSession);
        commands.startTest("John", "Doe");

        String result = commands.answer(1);

        assertTrue(result.contains("Test completed"));
        assertFalse(testSession.isTestInProgress());
    }

    @Test
    void showResult_shouldReturnResultsAndReset() {
        TestSession testSession = new TestSession();
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));

        TestCommands commands = new TestCommands(questionDao, testSession);
        commands.startTest("John", "Doe");
        commands.answer(1);

        String result = commands.showResult();

        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("1 out of 1"));
        assertEquals(0, testSession.getTotalQuestions());
    }

    @Test
    void isTestInProgress_shouldBeUnavailableWhenNotStarted() {
        TestSession testSession = new TestSession();
        TestCommands commands = new TestCommands(questionDao, testSession);

        assertFalse(commands.isTestInProgress().isAvailable());
    }

    @Test
    void isTestCompleted_shouldBeUnavailableWhenTestInProgress() {
        TestSession testSession = new TestSession();
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));

        TestCommands commands = new TestCommands(questionDao, testSession);
        commands.startTest("John", "Doe");

        assertFalse(commands.isTestCompleted().isAvailable());
    }
}

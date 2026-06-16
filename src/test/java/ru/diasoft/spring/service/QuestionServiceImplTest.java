package ru.diasoft.spring.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionServiceImplTest {

    @Mock
    private QuestionDao questionDao;

    @Mock
    private IOService ioService;

    @Mock
    private MessageSource messageSource;

    @Test
    void executeTest_shouldAskNameAndShowWelcome() {
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));
        when(ioService.readLineWithPrompt(any())).thenReturn("John", "Doe", "1");
        when(messageSource.getMessage(eq("prompt.firstname"), any(), any())).thenReturn("Enter your first name:");
        when(messageSource.getMessage(eq("prompt.lastname"), any(), any())).thenReturn("Enter your last name:");
        when(messageSource.getMessage(eq("welcome"), any(), any())).thenReturn("Welcome, John Doe!");
        when(messageSource.getMessage(eq("instructions"), any(), any())).thenReturn("Please answer...");
        when(messageSource.getMessage(eq("question.number"), any(), any())).thenReturn("Question 1: Q1?");
        when(messageSource.getMessage(eq("prompt.answer"), any(), any())).thenReturn("Your answer:");
        when(messageSource.getMessage(eq("answer.correct"), any(), any())).thenReturn("Correct!");
        when(messageSource.getMessage(eq("test.completed"), any(), any())).thenReturn("Test completed!");
        when(messageSource.getMessage(eq("test.results"), any(), any())).thenReturn("John Doe, you answered 1 out of 1 correctly.");
        when(messageSource.getMessage(eq("test.passed"), any(), any())).thenReturn("Congratulations! You PASSED!");

        QuestionServiceImpl service = new QuestionServiceImpl(questionDao, ioService, messageSource, 1, "en");
        service.executeTest();

        verify(ioService).readLineWithPrompt("Enter your first name:");
        verify(ioService).readLineWithPrompt("Enter your last name:");
        verify(ioService).printLine(contains("Welcome"));
    }

    @Test
    void executeTest_shouldAskAllQuestions() {
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0),
                new Question("Q2?", List.of("B1", "B2"), 1)
        ));
        when(ioService.readLineWithPrompt(any())).thenReturn("John", "Doe", "1", "1");
        when(messageSource.getMessage(anyString(), any(), any())).thenReturn("message");

        QuestionServiceImpl service = new QuestionServiceImpl(questionDao, ioService, messageSource, 1, "en");
        service.executeTest();

        verify(questionDao, times(1)).findAll();
    }

    @Test
    void executeTest_shouldShowCorrectWhenAnswerIsRight() {
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("Correct", "Wrong"), 0)
        ));
        when(ioService.readLineWithPrompt(any())).thenReturn("John", "Doe", "1");
        when(messageSource.getMessage(anyString(), any(), any())).thenReturn("message");
        when(messageSource.getMessage(eq("answer.correct"), any(), any())).thenReturn("Correct!");

        QuestionServiceImpl service = new QuestionServiceImpl(questionDao, ioService, messageSource, 1, "en");
        service.executeTest();

        verify(ioService).printLine("Correct!");
    }

    @Test
    void executeTest_shouldShowPassWhenScoreMeetsPassingScore() {
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));
        when(ioService.readLineWithPrompt(any())).thenReturn("John", "Doe", "1");
        when(messageSource.getMessage(anyString(), any(), any())).thenReturn("message");
        when(messageSource.getMessage(eq("test.passed"), any(), any())).thenReturn("Congratulations! You PASSED!");

        QuestionServiceImpl service = new QuestionServiceImpl(questionDao, ioService, messageSource, 1, "en");
        service.executeTest();

        verify(ioService).printLine("Congratulations! You PASSED!");
    }

    @Test
    void executeTest_shouldShowFailWhenScoreBelowPassingScore() {
        when(questionDao.findAll()).thenReturn(List.of(
                new Question("Q1?", List.of("A1", "A2"), 0)
        ));
        when(ioService.readLineWithPrompt(any())).thenReturn("John", "Doe", "2");
        when(messageSource.getMessage(anyString(), any(), any())).thenReturn("message");
        when(messageSource.getMessage(eq("test.failed"), any(), any())).thenReturn("Sorry, you FAILED!");

        QuestionServiceImpl service = new QuestionServiceImpl(questionDao, ioService, messageSource, 2, "en");
        service.executeTest();

        verify(ioService).printLine("Sorry, you FAILED!");
    }

    private static String contains(String text) {
        return argThat(s -> s != null && s.contains(text));
    }
}

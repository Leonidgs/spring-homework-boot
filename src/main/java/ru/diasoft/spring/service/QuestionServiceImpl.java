package ru.diasoft.spring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionDao dao;
    private final IOService ioService;
    private final MessageSource messageSource;
    private final int passingScore;
    private final Locale locale;

    public QuestionServiceImpl(QuestionDao dao, IOService ioService, MessageSource messageSource,
                              @Value("${passing.score}") int passingScore,
                              @Value("${application.locale:en}") String localeTag) {
        this.dao = dao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.passingScore = passingScore;
        this.locale = Locale.forLanguageTag(localeTag);
    }

    @Override
    public void executeTest() {
        String firstName = ioService.readLineWithPrompt(messageSource.getMessage("prompt.firstname", null, locale));
        String lastName = ioService.readLineWithPrompt(messageSource.getMessage("prompt.lastname", null, locale));

        ioService.printLine("");
        ioService.printLine(messageSource.getMessage("welcome", new Object[]{firstName, lastName}, locale));
        ioService.printLine(messageSource.getMessage("instructions", null, locale));
        ioService.printLine("");

        List<Question> questions = dao.findAll();
        int correctCount = 0;

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            ioService.printLine(messageSource.getMessage("question.number",
                    new Object[]{i + 1, question.getText()}, locale));
            List<String> answers = question.getAnswers();
            for (int j = 0; j < answers.size(); j++) {
                ioService.printLine("  " + (j + 1) + ". " + answers.get(j));
            }

            int userAnswer = readUserAnswer();

            if (userAnswer == question.getCorrectAnswerIndex()) {
                correctCount++;
                ioService.printLine(messageSource.getMessage("answer.correct", null, locale));
            } else {
                ioService.printLine(messageSource.getMessage("answer.incorrect",
                        new Object[]{question.getCorrectAnswerIndex() + 1,
                                answers.get(question.getCorrectAnswerIndex())}, locale));
            }
            ioService.printLine("");
        }

        ioService.printLine(messageSource.getMessage("test.completed", null, locale));
        ioService.printLine(messageSource.getMessage("test.results",
                new Object[]{firstName, lastName, correctCount, questions.size()}, locale));

        if (correctCount >= passingScore) {
            ioService.printLine(messageSource.getMessage("test.passed", null, locale));
        } else {
            ioService.printLine(messageSource.getMessage("test.failed",
                    new Object[]{passingScore}, locale));
        }
    }

    private int readUserAnswer() {
        String input = ioService.readLineWithPrompt(messageSource.getMessage("prompt.answer", null, locale));
        try {
            return Integer.parseInt(input.trim()) - 1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

package ru.diasoft.spring.config;

import org.springframework.shell.Availability;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellMethodAvailability;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;
import ru.diasoft.spring.service.TestSession;

import java.util.List;

@ShellComponent
public class TestCommands {

    private final QuestionDao questionDao;
    private final TestSession testSession;

    public TestCommands(QuestionDao questionDao, TestSession testSession) {
        this.questionDao = questionDao;
        this.testSession = testSession;
    }

    @ShellMethod(value = "Start the test with your name", key = {"start-test", "start"})
    public String startTest(@ShellOption({"-f", "--first"}) String firstName,
                            @ShellOption({"-l", "--last"}) String lastName) {
        List<Question> questions = questionDao.findAll();
        testSession.startTest(firstName, lastName, questions);
        return getWelcomeMessage(firstName, lastName) + "\n" + getCurrentQuestionDisplay();
    }

    @ShellMethod(value = "Answer the current question", key = {"answer", "a"})
    @ShellMethodAvailability("isTestInProgress")
    public String answer(@ShellOption int answerNumber) {
        int answerIndex = answerNumber - 1;
        testSession.answerQuestion(answerIndex);

        if (testSession.hasMoreQuestions()) {
            return getCurrentQuestionDisplay();
        } else {
            return "Test completed! Use 'show-result' to see your results.";
        }
    }

    @ShellMethod(value = "Show test results", key = {"show-result", "result", "r"})
    @ShellMethodAvailability("isTestCompleted")
    public String showResult() {
        int correct = testSession.getCorrectAnswersCount();
        int total = testSession.getTotalQuestions();
        String result = String.format("%s %s, you answered %d out of %d correctly.",
                testSession.getFirstName(), testSession.getLastName(), correct, total);
        testSession.reset();
        return result;
    }

    private String getWelcomeMessage(String firstName, String lastName) {
        return String.format("Welcome, %s %s! Let's start the test.", firstName, lastName);
    }

    private String getCurrentQuestionDisplay() {
        Question question = testSession.getCurrentQuestion();
        if (question == null) {
            return "No more questions.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("\nQuestion %d of %d: %s\n",
                testSession.getCurrentQuestionNumber(),
                testSession.getTotalQuestions(),
                question.getText()));

        List<String> answers = question.getAnswers();
        for (int i = 0; i < answers.size(); i++) {
            sb.append(String.format("  %d. %s\n", i + 1, answers.get(i)));
        }
        sb.append("Use 'answer <number>' to select your answer.");
        return sb.toString();
    }

    public Availability isTestInProgress() {
        return testSession.isTestInProgress()
                ? Availability.available()
                : Availability.unavailable("Test is not in progress. Use 'start-test' first.");
    }

    public Availability isTestCompleted() {
        return !testSession.isTestInProgress() && testSession.getTotalQuestions() > 0
                ? Availability.available()
                : Availability.unavailable("Test is not completed yet.");
    }
}

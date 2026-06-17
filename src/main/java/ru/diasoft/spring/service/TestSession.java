package ru.diasoft.spring.service;

import org.springframework.stereotype.Component;
import ru.diasoft.spring.domain.Question;

import java.util.List;

@Component
public class TestSession {

    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int correctAnswersCount = 0;
    private String firstName;
    private String lastName;
    private boolean testInProgress = false;

    public void startTest(String firstName, String lastName, List<Question> questions) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.questions = questions;
        this.currentQuestionIndex = 0;
        this.correctAnswersCount = 0;
        this.testInProgress = true;
    }

    public boolean isTestInProgress() {
        return testInProgress;
    }

    public boolean hasMoreQuestions() {
        return currentQuestionIndex < questions.size();
    }

    public Question getCurrentQuestion() {
        if (!hasMoreQuestions()) {
            return null;
        }
        return questions.get(currentQuestionIndex);
    }

    public void answerQuestion(int answerIndex) {
        Question question = getCurrentQuestion();
        if (question != null && answerIndex == question.getCorrectAnswerIndex()) {
            correctAnswersCount++;
        }
        currentQuestionIndex++;
        if (!hasMoreQuestions()) {
            testInProgress = false;
        }
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getCorrectAnswersCount() {
        return correctAnswersCount;
    }

    public int getTotalQuestions() {
        return questions != null ? questions.size() : 0;
    }

    public int getCurrentQuestionNumber() {
        return currentQuestionIndex + 1;
    }

    public void reset() {
        this.questions = null;
        this.currentQuestionIndex = 0;
        this.correctAnswersCount = 0;
        this.firstName = null;
        this.lastName = null;
        this.testInProgress = false;
    }
}

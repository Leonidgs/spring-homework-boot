package ru.diasoft.spring.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ru.diasoft.spring.service.QuestionService;

@Component
@ConditionalOnProperty(name = "test.run.enabled", havingValue = "true", matchIfMissing = false)
public class TestRunner implements CommandLineRunner {

    private final QuestionService questionService;

    public TestRunner(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Override
    public void run(String... args) {
        questionService.executeTest();
    }
}

package entity;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

public class QuestionAndAnswerTest {

    @Test
    void primaryAnswerTest() {
        // We initialize a question to test
        QuestionBuilder questionBuilder = new QuestionBuilder();
        Question testQuestion = questionBuilder.setQuestionText("Placeholder Question")
                .addAnswer("primaryAnswer1", List.of("variant1_1", "variant1_2"), 70)
                .addAnswer("primaryAnswer2", List.of("variant2_1", "variant2_2"), 30)
                .toQuestion();

        assertEquals(70, testQuestion.verifyAnswer("primaryAnswer1"));
        assertEquals(30, testQuestion.verifyAnswer("primaryAnswer2"));
    }

    @Test
    void variantAnswerTest() {
        // We initialize a question to test
        QuestionBuilder questionBuilder = new QuestionBuilder();
        Question testQuestion = questionBuilder.setQuestionText("Placeholder Question")
                .addAnswer("primaryAnswer1", List.of("variant1_1", "variant1_2"), 70)
                .addAnswer("primaryAnswer2", List.of("variant2_1", "variant2_2"), 30)
                .toQuestion();

        assertEquals(70, testQuestion.verifyAnswer("variant1_1"));
        assertEquals(30, testQuestion.verifyAnswer("variant2_1"));
    }

    @Test
    void incorrectAnswerTest() {
        // We initialize a question to test
        QuestionBuilder questionBuilder = new QuestionBuilder();
        Question testQuestion = questionBuilder.setQuestionText("Placeholder Question")
                .addAnswer("primaryAnswer1", List.of("variant1_1", "variant1_2"), 70)
                .addAnswer("primaryAnswer2", List.of("variant2_1", "variant2_2"), 30)
                .toQuestion();

        assertEquals(0, testQuestion.verifyAnswer("incorrectAnswer"));
    }
}

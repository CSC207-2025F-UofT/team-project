package entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TriviaAnswerTest {

    @Test
    void testIncorrectAnswer() {
        Trivia question = new Trivia(
                "Test",
                List.of("This is correct", "This is incorrect", "Incorrect Answer"),
                "This is correct");

        TriviaLock lock = new TriviaLock(
                "question",
                "Test question",
                "Correct!",
                Optional.of(question));

        // Submit an incorrect answer.
        DomainResult result =
                lock.submitAnswer("This is incorrect");

        // The question should remain locked.
        assertFalse(lock.isUnlocked());

        // The result should contain incorrect-answer feedback.
        assertEquals(
                "That answer is incorrect.",
                result.resultText());

        // The same question should remain available.
        assertSame(question, lock.getTrivia().orElseThrow());
    }
}
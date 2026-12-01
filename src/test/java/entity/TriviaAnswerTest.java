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
    @Test
    void testIgnoreCaseAndSpaces() {
        Trivia question = new Trivia(
                "Test",
                List.of(),
                "This is correct");

        // Ignore letter case and spaces around the answer.
        assertTrue(question.isCorrect("  THIS IS CORRECT  "));
    }

    @Test
    void testLeadingZero() {
        Trivia question = new Trivia(
                "Test",
                List.of(),
                "007");

        // Leading zeroes are part of the answer.
        assertTrue(question.isCorrect("007"));
        assertFalse(question.isCorrect("7"));
    }

    @Test
    void testInternalSpaces() {
        Trivia question = new Trivia(
                "Test",
                List.of(),
                "01 20");

        // Spaces inside the answer must be preserved.
        assertTrue(question.isCorrect("01 20"));
        assertFalse(question.isCorrect("0120"));
    }

    @Test
    void testAlreadyUnlocked() {
        Trivia question = new Trivia(
                "Test",
                List.of(),
                "This is correct");

        TriviaLock lock = new TriviaLock(
                "question",
                "Test question",
                "Correct!",
                Optional.of(question));

        // Pass the question first.
        lock.submitAnswer("This is correct");

        // Later answers should not change an unlocked question.
        DomainResult result =
                lock.submitAnswer("This is incorrect");

        assertEquals(ResultCode.ALREADY_UNLOCKED, result.code());
        assertFalse(result.changed());
        assertTrue(lock.isUnlocked());
        assertSame(question, lock.getTrivia().orElseThrow());
    }
}
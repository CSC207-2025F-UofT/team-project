package use_case.edit_quiz;

import entity.AnswerOption;
import entity.Question;
import entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EditHistoryTest {
    private EditHistory history;
    private Quiz first;
    private Quiz second;

    /** A question with the given text and two options. */
    private static Quiz quizWithQuestion(String text) {
        return new Quiz("Test quiz", List.of(new Question(text, List.of(
                new AnswerOption("A", Map.of()),
                new AnswerOption("B", Map.of())))));
    }

    @BeforeEach
    void setUp() {
        history = new EditHistory();
        first = quizWithQuestion("First");
        second = quizWithQuestion("Second");
    }

    /** 0 snapshots: a new history has nothing to undo. */
    @Test
    void testCanUndoEmptyIsFalse() {
        assertFalse(history.canUndo());
    }

    /** 1 snapshot: pop gives it back, then there is nothing left. */
    @Test
    void testPopOneSnapshot() {
        history.push(first);

        assertTrue(history.canUndo());
        assertEquals(first, history.pop());
        assertFalse(history.canUndo());
    }

    /** Multiple snapshots: pop gives the newest first. */
    @Test
    void testPopReturnsNewestFirst() {
        history.push(first);
        history.push(second);

        assertEquals(second, history.pop());
        assertEquals(first, history.pop());
        assertFalse(history.canUndo());
    }

    /** Popping an empty history, callers must check canUndo first. */
    @Test
    void testPopWhenEmptyThrows() {
        assertThrows(NoSuchElementException.class, () -> history.pop());
    }

    /** Clear removes every snapshot. */
    @Test
    void testClearRemovesAllSnapshots() {
        history.push(first);
        history.push(second);

        history.clear();

        assertFalse(history.canUndo());
    }
}

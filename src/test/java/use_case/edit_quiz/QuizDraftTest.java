package use_case.edit_quiz;

import entity.AnswerOption;
import entity.Question;
import entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class QuizDraftTest {
    private Quiz original;
    private QuizDraft draft;

    /** A question with the given text and two options. */
    private static Question question(String text) {
        return new Question(text, List.of(
                new AnswerOption("A", Map.of()),
                new AnswerOption("B", Map.of())));
    }

    private static List<String> texts(Quiz quiz) {
        return quiz.getQuestions().stream().map(Question::getText).toList();
    }

    @BeforeEach
    void setUp() {
        original = new Quiz("Test quiz", List.of(question("Q1"), question("Q2"), question("Q3")));
        draft = new QuizDraft(original);
    }

    /** Before any change. */
    @Test
    void testSnapshotReturnsStartingQuiz() {
        assertEquals(original, draft.snapshot());
    }

    /** Keep old content after the draft changes. */
    @Test
    void testSnapshotUnchangedAfterEdit() {
        Quiz before = draft.snapshot();

        draft.replaceQuestion(0, question("Q1 edited"));

        assertEquals(List.of("Q1", "Q2", "Q3"), texts(before));
        assertEquals(List.of("Q1 edited", "Q2", "Q3"), texts(draft.snapshot()));
    }

    /** Restore goes back to an earlier snapshot. */
    @Test
    void testRestoreGoesBackToSnapshot() {
        Quiz before = draft.snapshot();
        draft.removeQuestion(0);

        draft.restore(before);

        assertEquals(before, draft.snapshot());
        assertEquals(3, draft.getQuestionCount());
    }

    @Test
    void testGetQuestionCount() {
        assertEquals(3, draft.getQuestionCount());
    }

    /** Replace the first and last question. */
    @Test
    void testReplaceQuestionBeginningAndEnd() {
        draft.replaceQuestion(0, question("New first"));
        draft.replaceQuestion(2, question("New last"));

        assertEquals(List.of("New first", "Q2", "New last"), texts(draft.snapshot()));
        assertEquals("Test quiz", draft.snapshot().getTitle());
    }

    /** Inserting at the beginning, in the middle and at the end. */
    @Test
    void testInsertQuestionBeginningMiddleEnd() {
        draft.insertQuestion(0, question("New"));
        assertEquals(List.of("New", "Q1", "Q2", "Q3"), texts(draft.snapshot()));

        draft.restore(original);
        draft.insertQuestion(2, question("New"));
        assertEquals(List.of("Q1", "Q2", "New", "Q3"), texts(draft.snapshot()));

        draft.restore(original);
        draft.insertQuestion(3, question("New"));
        assertEquals(List.of("Q1", "Q2", "Q3", "New"), texts(draft.snapshot()));
    }

    /** Removing. */
    @Test
    void testRemoveQuestionBeginningMiddleEnd() {
        draft.removeQuestion(2);
        assertEquals(List.of("Q1", "Q2"), texts(draft.snapshot()));

        draft.restore(original);
        draft.removeQuestion(1);
        assertEquals(List.of("Q1", "Q3"), texts(draft.snapshot()));

        draft.restore(original);
        draft.removeQuestion(0);
        assertEquals(List.of("Q2", "Q3"), texts(draft.snapshot()));
    }

    /** Boundary, invalid index. */
    @Test
    void testRemoveQuestionOutOfRangeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> draft.removeQuestion(3));
    }
}

package use_case.edit_quiz;

import entity.AnswerOption;
import entity.Library;
import entity.Question;
import entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EditQuizInteractorTest {
    private FakeQuizDataAccess dataAccess;
    private RecordingPresenter presenter;
    private EditQuizInteractor interactor;

    /** A 2 question quiz. */
    private static Quiz smallQuiz() {
        return new Quiz("Test quiz", List.of(
                new Question("Q1", List.of(
                        new AnswerOption("Robarts option", Map.of(Library.ROBARTS, 2)),
                        new AnswerOption("Gerstein option", Map.of(Library.GERSTEIN, 2)))),
                new Question("Q2", List.of(
                        new AnswerOption("A", Map.of(Library.ROBARTS, 1)),
                        new AnswerOption("B", Map.of(Library.GERSTEIN, 1)),
                        new AnswerOption("C", Map.of(Library.GRAHAM, 3))))));
    }

    /** Keeps the quiz in a field, so tests can check what was saved. */
    private static class FakeQuizDataAccess implements EditQuizDataAccessInterface {
        private Quiz quiz = smallQuiz();

        @Override
        public Quiz getQuiz() {
            return quiz;
        }

        @Override
        public void saveQuiz(Quiz quiz) {
            this.quiz = quiz;
        }
    }

    /** Remember the last thing the interactor sent. */
    private static class RecordingPresenter implements EditQuizOutputBoundary {
        private EditQuizOutputData editor;
        private EditQuizOutputData saved;
        private String error;

        @Override
        public void prepareEditorView(EditQuizOutputData outputData) {
            editor = outputData;
        }

        @Override
        public void prepareSavedView(EditQuizOutputData outputData) {
            saved = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        void clear() {
            editor = null;
            saved = null;
            error = null;
        }
    }

    @BeforeEach
    void setUp() {
        dataAccess = new FakeQuizDataAccess();
        presenter = new RecordingPresenter();
        interactor = new EditQuizInteractor(dataAccess, presenter);
    }

    /** A row of weights: points for Robarts and Gerstein, 0 for the other libraries. */
    private static List<Integer> weights(int robarts, int gerstein) {
        return List.of(robarts, gerstein, 0, 0, 0, 0);
    }

    /** A valid change to Q1: new text, and option 2 now gives Gerstein 5. */
    private static EditQuizInputData validUpdate() {
        return new EditQuizInputData(0, "Q1 edited",
                List.of("Robarts option", "Gerstein option"),
                List.of(weights(2, 0), weights(0, 5)));
    }

    /**
     * Checks that a failed action showed the error and changed nothing.
     */
    private void assertFailedWithoutChange(String expectedError) {
        assertEquals(expectedError, presenter.error);
        assertNull(presenter.editor);
        assertDraftUnchanged();
    }

    /** Saves the draft and checks it is still the original quiz. */
    private void assertDraftUnchanged() {
        interactor.save();
        assertFalse(presenter.saved.canUndo());
        assertEquals("Q1", dataAccess.getQuiz().getQuestions().get(0).getText());
        assertEquals(2, dataAccess.getQuiz().getQuestionCount());
    }

    /** Loading shows every question, option and weight, with nothing to undo. */
    @Test
    void testLoadQuizShowsSavedQuiz() {
        interactor.loadQuiz();

        EditQuizOutputData output = presenter.editor;
        assertNotNull(output);
        assertEquals("Test quiz", output.getTitle());
        assertEquals(Library.values().length, output.getLibraryNames().size());
        assertEquals("Robarts Library", output.getLibraryNames().get(0));
        assertEquals(List.of("Q1", "Q2"), output.getQuestionTexts());
        assertEquals(List.of("A", "B", "C"), output.getOptionTexts().get(1));
        assertEquals(weights(2, 0), output.getWeights().get(0).get(0));
        assertEquals(List.of(0, 0, 3, 0, 0, 0), output.getWeights().get(1).get(2));
        assertFalse(output.canUndo());
        assertFalse(output.hasUnsavedChanges());
        assertEquals(Question.MIN_OPTIONS, output.getMinOptions());
        assertEquals(Question.MAX_OPTIONS, output.getMaxOptions());
    }

    /** A valid update changes the draft, can be undone, and is not saved yet. */
    @Test
    void testUpdateQuestionChangesDraftOnly() {
        interactor.updateQuestion(validUpdate());

        assertNull(presenter.error);
        assertEquals(List.of("Q1 edited", "Q2"), presenter.editor.getQuestionTexts());
        assertEquals(weights(0, 5), presenter.editor.getWeights().get(0).get(1));
        assertTrue(presenter.editor.canUndo());
        assertTrue(presenter.editor.hasUnsavedChanges());
        assertEquals("Q1", dataAccess.getQuiz().getQuestions().get(0).getText());
    }

    /** An update can add options, and extra spaces are removed from the text. */
    @Test
    void testUpdateQuestionCanAddOptionAndTrimsText() {
        interactor.updateQuestion(new EditQuizInputData(0, "  Q1 edited  ",
                List.of("Robarts option", "Gerstein option", "  New option "),
                List.of(weights(2, 0), weights(0, 2), weights(1, 1))));

        assertEquals("Q1 edited", presenter.editor.getQuestionTexts().get(0));
        assertEquals(List.of("Robarts option", "Gerstein option", "New option"),
                presenter.editor.getOptionTexts().get(0));
        assertEquals(weights(1, 1), presenter.editor.getWeights().get(0).get(2));
    }

    /** Boundary for invalid index. */
    @Test
    void testUpdateQuestionIndexOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(2, "Q3", List.of("A", "B"), List.of(weights(0, 0), weights(0, 0)))));
        assertDraftUnchanged();
    }

    /** Boundary for options. */
    @Test
    void testUpdateQuestionOneOptionThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(0, "Q1", List.of("A"), List.of(weights(0, 0)))));
        assertDraftUnchanged();
    }

    @Test
    void testUpdateQuestionNineOptionsThrows() {
        List<String> texts = List.of("1", "2", "3", "4", "5", "6", "7", "8", "9");
        List<List<Integer>> rows = texts.stream().map(t -> weights(0, 0)).toList();

        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(0, "Q1", texts, rows)));
        assertDraftUnchanged();
    }

    @Test
    void testUpdateQuestionEightOptionsWorks() {
        List<String> texts = List.of("1", "2", "3", "4", "5", "6", "7", "8");
        List<List<Integer>> rows = texts.stream().map(t -> weights(0, 0)).toList();

        interactor.updateQuestion(new EditQuizInputData(0, "Q1", texts, rows));

        assertEquals(8, presenter.editor.getOptionTexts().get(0).size());
    }

    /** Empty text. */
    @Test
    void testUpdateQuestionEmptyTextFails() {
        interactor.updateQuestion(new EditQuizInputData(0, "   ",
                List.of("A", "B"), List.of(weights(0, 0), weights(0, 0))));

        assertFailedWithoutChange("The question can't be empty.");
    }

    /** Each option needs its own row of weights. */
    @Test
    void testUpdateQuestionMissingWeightRowThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(0, "Q1", List.of("A", "B"), List.of(weights(0, 0)))));
        assertDraftUnchanged();
    }

    /** An empty option is rejected, and the message says which one. */
    @Test
    void testUpdateQuestionEmptyOptionFails() {
        interactor.updateQuestion(new EditQuizInputData(0, "Q1",
                List.of("A", ""), List.of(weights(0, 0), weights(0, 0))));

        assertFailedWithoutChange("Option 2 can't be empty.");
    }

    /** A row with fewer weights than libraries is rejected. */
    @Test
    void testUpdateQuestionShortWeightRowThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(0, "Q1", List.of("A", "B"), List.of(weights(0, 0), List.of(1, 2)))));
        assertDraftUnchanged();
    }

    /** Boundary for weights. */
    @Test
    void testUpdateQuestionNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.updateQuestion(
                new EditQuizInputData(0, "Q1", List.of("A", "B"), List.of(weights(-1, 0), weights(0, 0)))));
        assertDraftUnchanged();
    }

    /** Adding puts a blank question with two options and no points. */
    @Test
    void testAddQuestionAfterFirstPutsBlankQuestionSecond() {
        interactor.addQuestionAfter(0);

        EditQuizOutputData output = presenter.editor;
        assertEquals(List.of("Q1", "New question", "Q2"), output.getQuestionTexts());
        assertEquals(List.of("Option 1", "Option 2"), output.getOptionTexts().get(1));
        assertEquals(weights(0, 0), output.getWeights().get(1).get(0));
        assertTrue(output.canUndo());
        assertTrue(output.hasUnsavedChanges());
    }

    @Test
    void testAddQuestionAfterLastPutsItAtEnd() {
        interactor.addQuestionAfter(1);

        assertEquals(List.of("Q1", "Q2", "New question"), presenter.editor.getQuestionTexts());
    }

    @Test
    void testAddQuestionAfterIndexOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.addQuestionAfter(2));
        assertDraftUnchanged();
    }

    /** Removing a question takes it out of the draft and can be undone. */
    @Test
    void testRemoveQuestionRemovesIt() {
        interactor.removeQuestion(0);

        assertNull(presenter.error);
        assertEquals(List.of("Q2"), presenter.editor.getQuestionTexts());
        assertTrue(presenter.editor.canUndo());
    }

    /** Boundary before the first question. */
    @Test
    void testRemoveQuestionIndexOutOfRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> interactor.removeQuestion(-1));
        assertDraftUnchanged();
    }

    /** The quiz must keep at least one question. */
    @Test
    void testRemoveLastQuestionThrows() {
        interactor.removeQuestion(1);
        presenter.clear();

        assertThrows(IllegalStateException.class, () -> interactor.removeQuestion(0));
        assertNull(presenter.editor);
    }

    /** Each undo goes back one change, newest first. */
    @Test
    void testUndoGoesBackOneChangeAtATime() {
        interactor.updateQuestion(validUpdate());
        interactor.addQuestionAfter(0);

        interactor.undo();
        assertEquals(List.of("Q1 edited", "Q2"), presenter.editor.getQuestionTexts());
        assertTrue(presenter.editor.canUndo());
        assertTrue(presenter.editor.hasUnsavedChanges());

        interactor.undo();
        assertEquals(List.of("Q1", "Q2"), presenter.editor.getQuestionTexts());
        assertFalse(presenter.editor.canUndo());
        assertFalse(presenter.editor.hasUnsavedChanges());
    }


    /** Undo a saved change makes the draft different from the saved quiz again. */
    @Test
    void testUndoAfterSaveHasUnsavedChanges() {
        interactor.updateQuestion(validUpdate());
        interactor.save();
        interactor.undo();

        assertEquals(List.of("Q1", "Q2"), presenter.editor.getQuestionTexts());
        assertTrue(presenter.editor.hasUnsavedChanges());
    }

    /** Undo with no earlier change shows an error. */
    @Test
    void testUndoWithNothingToUndoThrows() {
        assertThrows(IllegalStateException.class, () -> interactor.undo());
        assertNull(presenter.editor);
    }

    /** Saving hands the draft to data access; undo still works afterwards. */
    @Test
    void testSaveStoresDraft() {
        interactor.updateQuestion(validUpdate());

        interactor.save();

        assertNotNull(presenter.saved);
        assertTrue(presenter.saved.canUndo());
        assertFalse(presenter.saved.hasUnsavedChanges());
        assertEquals("Q1 edited", dataAccess.getQuiz().getQuestions().get(0).getText());
        assertEquals(5, dataAccess.getQuiz().getQuestions().get(0).getOption(1).getWeight(Library.GERSTEIN));
    }

    /** Loading again throws away unsaved changes and the undo history. */
    @Test
    void testLoadQuizDiscardsUnsavedChanges() {
        interactor.updateQuestion(validUpdate());

        interactor.loadQuiz();

        assertEquals(List.of("Q1", "Q2"), presenter.editor.getQuestionTexts());
        assertFalse(presenter.editor.canUndo());
        assertFalse(presenter.editor.hasUnsavedChanges());
    }
}

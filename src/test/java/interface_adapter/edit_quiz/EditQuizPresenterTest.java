package interface_adapter.edit_quiz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.edit_quiz.EditQuizOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EditQuizPresenterTest {
    private EditQuizViewModel viewModel;
    private EditQuizPresenter presenter;
    private List<String> events;

    /** A question draft with two options and two libraries.
     *  The same flag is used for "can undo" and "has unsaved changes"
     *  */
    private static EditQuizOutputData draft(String questionText, boolean canUndo) {
        return new EditQuizOutputData("Test quiz",
                List.of("Robarts Library", "Gerstein Library"),
                List.of(questionText),
                List.of(List.of("A", "B")),
                List.of(List.of(List.of(2, 0), List.of(0, 1))),
                2, 8, canUndo, canUndo);
    }

    @BeforeEach
    void setUp() {
        viewModel = new EditQuizViewModel();
        presenter = new EditQuizPresenter(viewModel);
        events = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> events.add(event.getPropertyName()));
    }

    /** Every part of the draft is copied into the view model. */
    @Test
    void testPrepareEditorViewCopiesDraft() {
        presenter.prepareEditorView(draft("Q1", true));

        assertEquals("Test quiz", viewModel.getTitle());
        assertEquals(List.of("Robarts Library", "Gerstein Library"), viewModel.getLibraryNames());
        assertEquals(1, viewModel.getQuestionCount());
        assertEquals(List.of("Q1"), viewModel.getQuestionTexts());
        assertEquals(List.of("A", "B"), viewModel.getOptionTexts().get(0));
        assertEquals(List.of(0, 1), viewModel.getWeights().get(0).get(1));
        assertTrue(viewModel.canUndo());
        assertTrue(viewModel.hasUnsavedChanges());
        assertEquals(2, viewModel.getMinOptions());
        assertEquals(8, viewModel.getMaxOptions());
        assertNull(viewModel.getMessage());
        assertNull(viewModel.getError());
        assertEquals(List.of("state"), events);
    }

    /** A successful change clears the error and message left from earlier. */
    @Test
    void testPrepareEditorViewClearsOldErrorAndMessage() {
        presenter.prepareSavedView(draft("Q1", false));
        presenter.prepareFailView("old error");

        presenter.prepareEditorView(draft("Q1 edited", true));

        assertNull(viewModel.getMessage());
        assertNull(viewModel.getError());
        assertEquals(List.of("Q1 edited"), viewModel.getQuestionTexts());
    }

    /** Saving the draft. */
    @Test
    void testPrepareSavedViewShowsMessage() {
        presenter.prepareFailView("old error");

        presenter.prepareSavedView(draft("Q1 edited", true));

        assertEquals(EditQuizPresenter.SAVED_MESSAGE, viewModel.getMessage());
        assertNull(viewModel.getError());
        assertEquals(List.of("Q1 edited"), viewModel.getQuestionTexts());
        assertTrue(viewModel.canUndo());
    }

    /** An error keeps the current draft on screen and only adds the warning. */
    @Test
    void testPrepareFailViewKeepsDraft() {
        presenter.prepareSavedView(draft("Q1", false));

        presenter.prepareFailView("The question can't be empty.");

        assertEquals("The question can't be empty.", viewModel.getError());
        assertNull(viewModel.getMessage());
        assertEquals(List.of("Q1"), viewModel.getQuestionTexts());
        assertFalse(viewModel.canUndo());
    }

    /** Tells the view  once. */
    @Test
    void testEachMethodNotifiesViewOnce() {
        presenter.prepareEditorView(draft("Q1", false));
        presenter.prepareSavedView(draft("Q1", false));
        presenter.prepareFailView("error");

        assertEquals(3, events.size());
    }
}

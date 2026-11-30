package use_case.add_flashcard;

import data_access.InMemoryStudySetDataAccessObject;
import entity.Flashcard;
import entity.StudySet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the Add Flashcard use case (Use Case 1).
 */
public class AddFlashcardInteractorTest {
    private final InMemoryStudySetDataAccessObject dao = new InMemoryStudySetDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final AddFlashcardInteractor interactor = new AddFlashcardInteractor(dao, presenter);
    private StudySet studySet;

    @Before public void setUp() {
        studySet = new StudySet("set-1", "Biology");
        studySet.getCardsList().addCard(new Flashcard("What is DNA?", "A molecule"));
        dao.save("user", studySet);
    }

    @Test public void addsFlashcardToEndOfStudySet() {
        add("What is RNA?", "Another molecule");
        assertNull(presenter.error);
        assertEquals("set-1", presenter.output.getStudySetId());
        assertEquals(2, presenter.output.getCardCount());
        assertEquals(2, studySet.getCardsList().size());
        assertCard(1, "What is RNA?", "Another molecule");
    }

    @Test public void keepsExistingFlashcardsUnchanged() {
        add("What is RNA?", "Another molecule");
        assertCard(0, "What is DNA?", "A molecule");
    }

    @Test public void trimsSpacesAroundQuestionAndAnswer() {
        add("   What is RNA?  ", "  Another molecule ");
        assertCard(1, "What is RNA?", "Another molecule");
    }

    @Test public void canAddSeveralFlashcardsInARow() {
        add("Q1", "A1");
        add("Q2", "A2");
        assertEquals(3, presenter.output.getCardCount());
        assertCard(1, "Q1", "A1");
        assertCard(2, "Q2", "A2");
    }

    @Test public void addedFlashcardIsThereWhenStudySetIsLoadedAgain() {
        add("What is RNA?", "Another molecule");
        final StudySet loaded = dao.getStudySetById("set-1");
        assertEquals(2, loaded.getCardsList().size());
        assertEquals("What is RNA?", loaded.getCardsList().getCards().get(1).getQuestion());
    }

    @Test public void rejectsEmptyQuestion() {
        reject("   ", "Another molecule", "question");
    }

    @Test public void rejectsEmptyAnswer() {
        reject("What is RNA?", "", "answer");
    }

    @Test public void rejectsNullFields() {
        reject(null, null, "question");
    }

    @Test public void failsWhenStudySetIsMissing() {
        interactor.execute(new AddFlashcardInputData("missing", "Q", "A"));
        assertNull(presenter.output);
        assertTrue(presenter.error, presenter.error.contains("study set"));
        assertEquals(1, studySet.getCardsList().size());
    }

    private void add(String question, String answer) {
        interactor.execute(new AddFlashcardInputData("set-1", question, answer));
    }

    private void reject(String question, String answer, String expectedInMessage) {
        add(question, answer);
        assertNull(presenter.output);
        assertNotNull(presenter.error);
        assertTrue(presenter.error, presenter.error.contains(expectedInMessage));
        assertEquals(1, studySet.getCardsList().size());
        assertCard(0, "What is DNA?", "A molecule");
    }

    private void assertCard(int index, String question, String answer) {
        final Flashcard card = studySet.getCardsList().getCards().get(index);
        assertEquals(question, card.getQuestion());
        assertEquals(answer, card.getAnswer());
    }

    private static class RecordingPresenter implements AddFlashcardOutputBoundary {
        AddFlashcardOutputData output;
        String error;

        @Override public void prepareSuccessView(AddFlashcardOutputData outputData) {
            output = outputData;
        }

        @Override public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}

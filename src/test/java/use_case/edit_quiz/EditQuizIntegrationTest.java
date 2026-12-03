package use_case.edit_quiz;

import data_access.InMemoryQuizDataAccessObject;
import entity.Library;
import interface_adapter.edit_quiz.EditQuizController;
import interface_adapter.edit_quiz.EditQuizPresenter;
import interface_adapter.edit_quiz.EditQuizViewModel;
import interface_adapter.take_quiz.TakeQuizController;
import interface_adapter.take_quiz.TakeQuizPresenter;
import interface_adapter.take_quiz.TakeQuizViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.take_quiz.TakeQuizInteractor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Edit quiz and Take quiz share one real InMemoryQuizDataAccessObject,
 * Checks that a saved edit reaches Take quiz, and that an unsaved one does not.
 */

public class EditQuizIntegrationTest {
    private EditQuizViewModel editViewModel;
    private EditQuizController editController;
    private TakeQuizViewModel takeViewModel;
    private TakeQuizController takeController;

    @BeforeEach
    void setUp() {
        InMemoryQuizDataAccessObject quizDAO = new InMemoryQuizDataAccessObject();

        editViewModel = new EditQuizViewModel();
        editController = new EditQuizController(
                new EditQuizInteractor(quizDAO, new EditQuizPresenter(editViewModel)));

        takeViewModel = new TakeQuizViewModel();
        takeController = new TakeQuizController(
                new TakeQuizInteractor(quizDAO, new TakeQuizPresenter(takeViewModel)));

        editController.loadQuiz();
    }

    private void renameFirstQuestion(String newText) {
        editController.updateQuestion(0, newText,
                editViewModel.getOptionTexts().get(0), editViewModel.getWeights().get(0));
    }

    @Test
    void savedEditShowsUpInTakeQuiz() {
        renameFirstQuestion("Edited first question");
        editController.save();

        takeController.execute(List.of());

        assertEquals("Edited first question", takeViewModel.getQuestionText());
    }

    @Test
    void unsavedEditDoesNotShowUpInTakeQuiz() {
        takeController.execute(List.of());
        String original = takeViewModel.getQuestionText();

        renameFirstQuestion("Never saved");
        takeController.execute(List.of());

        assertEquals(original, takeViewModel.getQuestionText());
    }

    @Test
    void addedQuestionIsCountedInTakeQuiz() {
        int before = editViewModel.getQuestionCount();
        editController.addQuestionAfter(0);
        editController.save();

        takeController.execute(List.of());

        assertEquals(before + 1, takeViewModel.getTotalQuestions());
    }

    @Test
    void savedWeightsDecideTheMatchedLibrary() {
        // Keep only one question
        while (editViewModel.getQuestionCount() > 1) {
            editController.removeQuestion(0);
        }
        // Option 1 gives 5 points to Thomas Fisher and nothing to the others
        List<List<Integer>> weights = new ArrayList<>();
        for (int o = 0; o < 2; o++) {
            List<Integer> row = new ArrayList<>();
            for (Library library : Library.values()) {
                row.add(o == 0 && library == Library.THOMAS_FISHER ? 5 : 0);
            }
            weights.add(row);
        }
        editController.updateQuestion(0, "Only question", List.of("Fisher", "Nothing"), weights);
        editController.save();

        takeController.execute(List.of(0));

        assertEquals(Library.THOMAS_FISHER.name(), takeViewModel.getMatchedLibraryId());
    }

    @Test
    void takeQuizStartsOverOnEditedQuizAfterSave() {
        // Halfway through the old quiz
        takeController.execute(List.of(0, 0));
        int before = editViewModel.getQuestionCount();

        editController.removeQuestion(0);
        editController.save();
        // Start Take quiz again with no answers
        takeController.execute(List.of());

        assertEquals(0, takeViewModel.getAnsweredCount());
        assertEquals(before - 1, takeViewModel.getTotalQuestions());
        assertEquals(editViewModel.getQuestionTexts().get(0), takeViewModel.getQuestionText());
    }
}

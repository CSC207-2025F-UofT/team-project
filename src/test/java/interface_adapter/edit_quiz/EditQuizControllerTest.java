package interface_adapter.edit_quiz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.edit_quiz.EditQuizInputBoundary;
import use_case.edit_quiz.EditQuizInputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Use a fake input boundary that records each call.
 */
public class EditQuizControllerTest {
    private RecordingInteractor interactor;
    private EditQuizController controller;

    private static class RecordingInteractor implements EditQuizInputBoundary {
        private final List<String> calls = new ArrayList<>();
        private EditQuizInputData inputData;

        @Override
        public void loadQuiz() {
            calls.add("load");
        }

        @Override
        public void updateQuestion(EditQuizInputData data) {
            calls.add("update");
            inputData = data;
        }

        @Override
        public void addQuestionAfter(int questionIndex) {
            calls.add("add after " + questionIndex);
        }

        @Override
        public void removeQuestion(int questionIndex) {
            calls.add("remove " + questionIndex);
        }

        @Override
        public void undo() {
            calls.add("undo");
        }

        @Override
        public void save() {
            calls.add("save");
        }
    }

    @BeforeEach
    void setUp() {
        interactor = new RecordingInteractor();
        controller = new EditQuizController(interactor);
    }

    @Test
    void testUpdateQuestionPassesContent() {
        controller.updateQuestion(1, "Q2", List.of("A", "B"),
                List.of(List.of(1, 0, 0, 0, 0, 0), List.of(0, 2, 0, 0, 0, 0)));

        assertEquals(List.of("update"), interactor.calls);
        assertEquals(1, interactor.inputData.getQuestionIndex());
        assertEquals("Q2", interactor.inputData.getQuestionText());
        assertEquals(List.of("A", "B"), interactor.inputData.getOptionTexts());
        assertEquals(List.of(0, 2, 0, 0, 0, 0), interactor.inputData.getWeights().get(1));
    }

    @Test
    void testOtherActionsCallTheUseCase() {
        controller.loadQuiz();
        controller.addQuestionAfter(2);
        controller.removeQuestion(3);
        controller.undo();
        controller.save();

        assertEquals(List.of("load", "add after 2", "remove 3", "undo", "save"), interactor.calls);
    }
}

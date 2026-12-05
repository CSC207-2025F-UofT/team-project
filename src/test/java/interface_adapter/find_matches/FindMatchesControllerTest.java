package interface_adapter.find_matches;

import org.junit.jupiter.api.Test;
import use_case.QuizResultData;
import use_case.find_matches.FindMatchesInputBoundary;
import use_case.find_matches.FindMatchesInputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FindMatchesControllerTest {

    private static class RecordingInteractor
            implements FindMatchesInputBoundary {

        private FindMatchesInputData receivedInput;

        @Override
        public void execute(FindMatchesInputData inputData) {
            receivedInput = inputData;
        }
    }

    @Test
    void passesCorrectQuizResultToInteractor() {
        RecordingInteractor interactor = new RecordingInteractor();

        FindMatchesController controller =
                new FindMatchesController(interactor);

        QuizResultData result = new QuizResultData(
                "Alice",
                LocalDate.now(),
                List.of(0, 1, 2),
                "ROBARTS"
        );

        controller.execute(result);

        assertNotNull(interactor.receivedInput);
        assertSame(result,
                interactor.receivedInput.getCurrentResult());
    }

    @Test
    void passesNullResultToInteractorForValidation() {
        RecordingInteractor interactor = new RecordingInteractor();

        FindMatchesController controller =
                new FindMatchesController(interactor);

        controller.execute(null);

        assertNotNull(interactor.receivedInput);
        assertNull(interactor.receivedInput.getCurrentResult());
    }
}

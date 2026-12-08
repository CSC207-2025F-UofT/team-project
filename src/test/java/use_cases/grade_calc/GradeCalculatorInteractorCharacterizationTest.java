package use_cases.grade_calc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GradeCalculatorInteractorCharacterizationTest {

    @Test
    void calculatesRunningPredictedAndRequiredGrades() {
        ResultCapture capture = new ResultCapture();
        GradeCalculatorInteractor interactor = new GradeCalculatorInteractor(capture);

        interactor.calculate(new GradeCalculatorInputData(new Object[][]{
                {"Midterm", 50.0, 40.0, 40.0},
                {"Final", 100.0, null, 60.0}
        }, 80.0));

        assertEquals(80.0, capture.result.getAverage(), 1e-9);
        assertEquals(80.0, capture.result.getPredicted(), 1e-9);
        assertEquals(40.0, capture.result.getWeightCompleted(), 1e-9);
        assertEquals(80.0, capture.result.getRequiredAverage(), 1e-9);
    }

    @Test
    void skipsIncompleteRowsAndFailsWhenTotalWeightExceedsOneHundred() {
        ResultCapture capture = new ResultCapture();
        GradeCalculatorInteractor interactor = new GradeCalculatorInteractor(capture);

        interactor.calculate(new GradeCalculatorInputData(new Object[][]{
                {"Blank", null, null, null},
                {"A", 10.0, 8.0, 60.0},
                {"B", 10.0, null, 50.0}
        }));

        assertTrue(capture.error.contains("more than 100%"));
        assertNull(capture.result);
    }

    private static final class ResultCapture implements GradeCalculatorOutputBoundary {
        private GradeCalculatorOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(GradeCalculatorOutputData response) {
            result = response;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}

package workout.use_cases;

import workout.use_cases.submit_workout_draft.SubmitWorkoutDraftOutputBoundary;
import workout.use_cases.submit_workout_draft.SubmitWorkoutDraftOutputData;

/**
 * A simple presenter used to test the SubmitWorkoutDraft use case.
 */
public class TestSubmitWorkoutDraftPresenter implements SubmitWorkoutDraftOutputBoundary {

    private boolean success;
    private String errorMessage;
    private SubmitWorkoutDraftOutputData outputData;

    /**
     * Records a successful submission.
     *
     * @param outputData the output data containing the submitted workout
     */
    @Override
    public void prepareSuccessView(SubmitWorkoutDraftOutputData outputData) {
        this.success = true;
        this.outputData = outputData;
    }

    /**
     * Records a failed submission.
     *
     * @param errorMessage the reason submission failed
     */
    @Override
    public void prepareFailView(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
    }

    /**
     * Returns whether submission succeeded.
     *
     * @return true if submission succeeded; false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the error message.
     *
     * @return the failure message, or null if none was recorded
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns the output data.
     *
     * @return the output data, or null if submission did not succeed
     */
    public SubmitWorkoutDraftOutputData getOutputData() {
        return outputData;
    }
}

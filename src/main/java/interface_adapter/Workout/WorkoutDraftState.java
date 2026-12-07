package interface_adapter.Workout;

import use_case.log_workout.WorkoutDraftData;

import java.util.ArrayList;
import java.util.List;

public class WorkoutDraftState {

    private String errorMessage;
    private WorkoutDraftData workoutDraft;
    private List<String> uncommittedRoutineExercises;

    /**
     * Returns the current workout draft data.
     *
     * @return the current workout draft
     */
    public WorkoutDraftData getWorkoutDraft() {
        return workoutDraft;
    }

    /**
     * Sets the current workout draft data.
     *
     * @param workoutDraft the workout draft to store
     */
    public void setWorkoutDraft(WorkoutDraftData workoutDraft) {
        this.workoutDraft = workoutDraft;
    }

    /**
     * Returns the current error message.
     *
     * @return the error message, or null if there is no error
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message for the view.
     *
     * @param errorMessage the error message to display
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<String> getUncommittedRoutineExercises() {
        return uncommittedRoutineExercises;
    }

    public void setUncommittedRoutineExercises(List<String> uncommittedRoutineExercises) {
        this.uncommittedRoutineExercises = new ArrayList<>(uncommittedRoutineExercises);
    }

    public void removeUncommittedRoutineExercise(int index) {
        uncommittedRoutineExercises.remove(index);
    }

}

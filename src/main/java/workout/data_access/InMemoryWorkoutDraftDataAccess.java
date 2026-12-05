package workout.data_access;

import workout.entities.WorkoutDraft;

/**
 * Provides an in-memory implementation of workout draft data access.
 */
public class InMemoryWorkoutDraftDataAccess implements WorkoutDraftDataAccessInterface {

    private WorkoutDraft draft;

    /**
     * Saves the current workout draft.
     *
     * @param draft the workout draft to save
     */
    @Override
    public void saveDraft(WorkoutDraft draft) {
        this.draft = draft;
    }

    /**
     * Retrieves the current workout draft.
     *
     * @return the current workout draft, or null if no draft exists
     */
    @Override
    public WorkoutDraft getDraft() {
        return draft;
    }

    /**
     * Clears the current workout draft.
     */
    @Override
    public void clearDraft() {
        draft = null;
    }
}

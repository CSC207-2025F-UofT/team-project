package workout.data_access;

import workout.entities.WorkoutDraft;

/**
 * Data Access Interface for managing the active workout draft.
 */
public interface WorkoutDraftDataAccessInterface {

    /**
     * Saves the current workout draft.
     *
     * @param draft the workout draft to save
     */
    void saveDraft(WorkoutDraft draft);

    /**
     * Retrieves the current workout draft.
     *
     * @return the current workout draft, or null if no draft exists
     */
    WorkoutDraft getDraft();

    /**
     * Clears the current workout draft.
     */
    void clearDraft();
}
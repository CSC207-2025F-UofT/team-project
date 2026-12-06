package use_case.log_workout.create_workout;

import java.time.LocalDateTime;

/**
 * The Input Data for the Create Workout Use Case.
 */
public class CreateWorkoutInputData {

    private final LocalDateTime dateTime;

    /**
     * Creates input data with the specified workout date and time.
     *
     * @param dateTime the date and time of the workout
     */
    public CreateWorkoutInputData(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    /**
     * Returns the workout date and time.
     *
     * @return the workout date and time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
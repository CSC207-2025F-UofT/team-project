package workout.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Represents the history of workouts completed by a user.
 * Workouts are organized chronologically, with the most recent first.
 */
public class WorkoutHistory {

    private final List<Workout> workouts;

    /**
     * Creates an empty WorkoutHistory.
     */
    public WorkoutHistory() {
        this.workouts = new ArrayList<>();
    }

    /**
     * Adds a workout to the history.
     *
     * @param workout the workout to add
     * @throws IllegalArgumentException if the workout is null
     *         or another workout has the same date and time
     */
    public void addWorkout(Workout workout) {
        if (workout == null) {
            throw new IllegalArgumentException("Workout cannot be null.");
        }

        for (Workout existingWorkout : this.workouts) {
            if (existingWorkout.getDateTime().equals(workout.getDateTime())) {
                throw new IllegalArgumentException(
                        "A workout with this date and time already exists.");
            }
        }

        this.workouts.add(workout);

        // Sorts the workouts by their LocalDateTime, in descending order.
        // This puts the newest workout first.
        this.workouts.sort(
                Comparator.comparing(Workout::getDateTime).reversed());
    }

    /**
     * Returns all workouts, with the most recent workout first.
     *
     * @return a list of workouts in reverse chronological order
     */
    public List<Workout> getWorkouts() {
        // Returns a copy of the list, so external code can't directly
        // modify the history's internal list.
        return new ArrayList<>(this.workouts);
    }

    /**
     * Retrieves a workout using its date and time.
     *
     * @param dateTime the date and time identifying the workout
     * @return the matching workout, or null if no matching workout exists
     * @throws IllegalArgumentException if dateTime is null
     */
    public Workout getWorkout(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date and time cannot be null.");
        }

        for (Workout workout : this.workouts) {
            if (workout.getDateTime().equals(dateTime)) {
                return workout;
            }
        }

        // If getWorkout() cannot find a matching workout, it returns null.
        return null;
    }
}
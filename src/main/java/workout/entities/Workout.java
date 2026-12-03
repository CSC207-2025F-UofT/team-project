package workout.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an individual workout session, including its date,
 * time, and the exercises performed.
 */
public class Workout {

    private final LocalDateTime dateTime;
    private final List<WorkoutExercise> workoutExercises;

    /**
     * Creates a Workout with the specified date and time.
     *
     * @param dateTime the date and time of the workout
     * @throws IllegalArgumentException if the date and time are null
     */
    public Workout(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date and time cannot be null.");
        }

        this.dateTime = dateTime;
        this.workoutExercises = new ArrayList<>();
    }

    /**
     * Adds an exercise to this workout.
     *
     * @param workoutExercise the exercise to add
     * @throws IllegalArgumentException if the workout exercise is null
     */
    public void addWorkoutExercise(WorkoutExercise workoutExercise) {
        if (workoutExercise == null) {
            throw new IllegalArgumentException("Workout exercise cannot be null.");
        }

        this.workoutExercises.add(workoutExercise);
    }

    /**
     * Removes the WorkoutExercise at the specified index.
     *
     * @param index the current index of the WorkoutExercise to remove
     * @return the removed WorkoutExercise
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public WorkoutExercise removeWorkoutExercise(int index) {
        return workoutExercises.remove(index);
    }

    /**
     * Moves a WorkoutExercise from its current index to a new index.
     *
     * @param currentIndex the current index of the WorkoutExercise
     * @param newIndex the desired final index of the WorkoutExercise
     * @throws IndexOutOfBoundsException if either index is invalid
     */
    public void reorderWorkoutExercises(int currentIndex, int newIndex) {
        if (currentIndex < 0 || currentIndex >= workoutExercises.size()) {
            throw new IndexOutOfBoundsException("Invalid current index.");
        }

        if (newIndex < 0 || newIndex >= workoutExercises.size()) {
            throw new IndexOutOfBoundsException("Invalid new index.");
        }

        WorkoutExercise workoutExercise = workoutExercises.remove(currentIndex);
        workoutExercises.add(newIndex, workoutExercise);
    }

    /**
     * Returns the date and time of this workout.
     *
     * @return the workout date and time
     */
    public LocalDateTime getDateTime() {
        return this.dateTime;
    }

    /**
     * Returns the exercises performed during this workout.
     *
     * @return a copy of the workout exercise list
     */
    public List<WorkoutExercise> getWorkoutExercises() {
        return new ArrayList<>(this.workoutExercises);
    }
}
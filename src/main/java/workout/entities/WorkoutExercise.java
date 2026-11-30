package workout.entities;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an exercise performed during a workout,
 * including the individual sets completed.
 */
public class WorkoutExercise {

    private final Exercise exercise;
    private final List<ExerciseSet> exerciseSets;

    /**
     * Creates a WorkoutExercise for the specified exercise.
     *
     * @param exercise the exercise being performed
     * @throws IllegalArgumentException if the exercise is null
     */
    public WorkoutExercise(Exercise exercise) {
        if (exercise == null) {
            throw new IllegalArgumentException("Exercise cannot be null.");
        }

        this.exercise = exercise;
        this.exerciseSets = new ArrayList<>();
    }

    /**
     * Adds a set to this WorkoutExercise.
     *
     * @param exerciseSet the set to add
     * @throws IllegalArgumentException if the set is null
     */
    public void addSet(ExerciseSet exerciseSet) {
        if (exerciseSet == null) {
            throw new IllegalArgumentException("Set cannot be null.");
        }

        this.exerciseSets.add(exerciseSet);
    }

    /**
     * Removes a set from this WorkoutExercise.
     *
     * @param index the index of the set to remove
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public void removeSet(int index) {
        this.exerciseSets.remove(index);
    }

    /**
     * Returns the exercise being performed.
     *
     * @return the exercise
     */
    public Exercise getExercise() {
        return this.exercise;
    }

    /**
     * Returns the sets performed for this exercise.
     *
     * @return the list of sets
     */
    public List<ExerciseSet> getSets() {
        return new ArrayList<>(this.exerciseSets);
    }
}
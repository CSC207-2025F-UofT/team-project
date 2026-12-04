package workout.use_cases.add_exercise;

import workout.entities.ExerciseSet;

/**
 * Holds the input data required to add a set to a workout exercise.
 */
public class AddSetInputData {

    private final int workoutExerciseIndex;
    private final ExerciseSet exerciseSet;

    /**
     * Constructs input data for adding a set.
     *
     * @param workoutExerciseIndex the index of the workout exercise
     * @param exerciseSet the set to add
     */
    public AddSetInputData(int workoutExerciseIndex, ExerciseSet exerciseSet) {
        this.workoutExerciseIndex = workoutExerciseIndex;
        this.exerciseSet = exerciseSet;
    }

    /**
     * Returns the index of the workout exercise.
     *
     * @return the workout exercise index
     */
    int getWorkoutExerciseIndex() {
        return workoutExerciseIndex;
    }

    /**
     * Returns the set to add.
     *
     * @return the exercise set
     */
    ExerciseSet getExerciseSet() {
        return exerciseSet;
    }
}

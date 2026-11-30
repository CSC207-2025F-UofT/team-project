package workout.entities;

//Named the class ExerciseSet instead to avoid confusion with java.util.Set
/**
 * Represents an individual set performed during an exercise.
 * Stores the measurements recorded for the set, such as
 * repetitions, weight, duration, and pace.
 */
public class ExerciseSet {

    private final Integer reps;
    private final Weight weight;
    private final Time duration;
    private final Pace pace;

    /**
     * Creates a Set with the specified measurements.
     *
     * @param reps the number of repetitions performed
     * @param weight the weight used
     * @param duration the duration of the set
     * @param pace the speed calculated for the set
     */
    public ExerciseSet(Integer reps, Weight weight, Time duration, Pace pace) {
        if (reps != null && reps < 0) {
            throw new IllegalArgumentException(
                    "Repetitions cannot be negative.");
        }

        this.reps = reps;
        this.weight = weight;
        this.duration = duration;
        this.pace = pace;
    }

    /**
     * Returns the number of repetitions performed.
     *
     * @return the number of repetitions, or null if not provided
     */
    public Integer getReps() {
        return this.reps;
    }

    /**
     * Returns the weight used.
     *
     * @return the weight, or null if not provided
     */
    public Weight getWeight() {
        return this.weight;
    }

    /**
     * Returns the duration of the set.
     *
     * @return the duration, or null if not provided
     */
    public Time getDuration() {
        return this.duration;
    }

    /**
     * Returns the pace of the set.
     *
     * @return the pace, or null if not provided
     */
    public Pace getPace() {
        return this.pace;
    }
}
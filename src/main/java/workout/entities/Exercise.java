package workout.entities;

/**
 * Represents an exercise that a user can perform during a workout.
 */
public class Exercise {
    private final String name;
    private final String description;

    /**
     * Creates an Exercise with the given name and description.
     *
     * @param name the name of the exercise
     * @param description a description of the exercise
     */
    public Exercise(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Returns the name of this exercise.
     *
     * @return the exercise name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description of this exercise.
     *
     * @return the exercise description
     */
    public String getDescription() {
        return description;
    }
}
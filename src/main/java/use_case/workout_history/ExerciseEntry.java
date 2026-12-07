package use_case.workout_history;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable output data representation of a logged exercise for workout history views.
 */
public final class ExerciseEntry {
    private final String name;
    private final LocalDateTime date;
    private final int sets;
    private final double repsOrTime;
    private final double weightOrPace;

    /**
     * Creates a new {@code ExerciseEntry}.
     *
     * @param name the name of the exercise
     * @param date the timestamp when the exercise was logged
     * @param sets the number of sets completed
     * @param repsOrTime the number of repetitions or duration
     * @param weightOrPace the weight used or pace recorded
     */
    public ExerciseEntry(String name, LocalDateTime date,
                         int sets, double repsOrTime, double weightOrPace) {
        this.name = Objects.requireNonNull(name, "name");
        this.date = Objects.requireNonNull(date, "date");
        this.sets = sets;
        this.repsOrTime = repsOrTime;
        this.weightOrPace = weightOrPace;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public int getSets() {
        return sets;
    }

    public double getRepsOrTime() {
        return repsOrTime;
    }

    public double getWeightOrPace() {
        return weightOrPace;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExerciseEntry)) {
            return false;
        }
        ExerciseEntry that = (ExerciseEntry) o;
        return sets == that.sets
                && Double.compare(repsOrTime, that.repsOrTime) == 0
                && Double.compare(weightOrPace, that.weightOrPace) == 0
                && name.equals(that.name)
                && date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date, sets, repsOrTime, weightOrPace);
    }

    @Override
    public String toString() {
        return "ExerciseEntry{name='" + name + "', date=" + date + ", sets=" + sets
                + ", repsOrTime=" + repsOrTime + ", weightOrPace=" + weightOrPace + '}';
    }
}

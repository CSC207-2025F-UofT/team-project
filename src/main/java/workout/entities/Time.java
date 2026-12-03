package workout.entities;

/**
 * Represents a duration of time measured in hours, minutes, and seconds.
 */
public class Time {
    private final int hours;
    private final int minutes;
    private final int seconds;

    /**
     * Creates a Time object with the specified duration.
     *
     * @param hours the number of hours (must be 0 or greater)
     * @param minutes the number of minutes (must be between 0 and 59)
     * @param seconds the number of seconds (must be between 0 and 59)
     * @throws IllegalArgumentException if any of the values are invalid
     */
    public Time(int hours, int minutes, int seconds) {
        if (hours < 0) {
            throw new IllegalArgumentException("Hours cannot be negative.");
        }

        if (minutes < 0 || minutes > 59) {
            throw new IllegalArgumentException("Minutes must be between 0 and 59.");
        }

        if (seconds < 0 || seconds > 59) {
            throw new IllegalArgumentException("Seconds must be between 0 and 59.");
        }

        this.hours = hours;
        this.minutes = minutes;
        this.seconds = seconds;
    }

    /**
     * Returns the number of hours.
     *
     * @return the hours
     */
    public int getHours() {
        return this.hours;
    }

    /**
     * Returns the number of minutes.
     *
     * @return the minutes
     */
    public int getMinutes() {
        return this.minutes;
    }

    /**
     * Returns the number of seconds.
     *
     * @return the seconds
     */
    public int getSeconds() {
        return this.seconds;
    }

    /**
     * Returns the total duration converted into seconds.
     *
     * @return the total duration in seconds
     */
    public int getTotalSeconds() {
        return (this.hours * 3600) + (this.minutes * 60) + this.seconds;
    }
}
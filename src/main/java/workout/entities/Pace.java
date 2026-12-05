package workout.entities;

/**
 * Represents a speed measurement calculated from a distance and elapsed time.
 */
public class Pace {

    /**
     * Represents the available units for measuring distance.
     */
    public enum DistanceUnit {
        METRES,
        KILOMETRES,
        MILES
    }

    /**
     * Represents the available units for measuring time.
     */
    public enum TimeUnit {
        SECONDS,
        MINUTES,
        HOURS
    }

    private final double distance;
    private final DistanceUnit distanceUnit;
    private final Time time;

    /**
     * Creates a Pace using the specified distance and elapsed time.
     *
     * @param distance the numerical distance travelled
     * @param distanceUnit the unit used to measure the distance
     * @param time the elapsed time taken to travel the distance
     * @throws IllegalArgumentException if the distance is negative or not finite,
     *         the distance unit is null, or the time is null or zero
     */
    public Pace(double distance, DistanceUnit distanceUnit, Time time) {
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException("Invalid distance value.");
        }

        if (distanceUnit == null) {
            throw new IllegalArgumentException("Distance unit cannot be null.");
        }

        if (time == null || time.getTotalSeconds() == 0) {
            throw new IllegalArgumentException("Elapsed time must be greater than zero.");
        }

        this.distance = distance;
        this.distanceUnit = distanceUnit;
        this.time = time;
    }

    /**
     * Returns the original numerical distance.
     *
     * @return the original distance value
     */
    public double getDistance() {
        return this.distance;
    }

    /**
     * Returns the original distance unit.
     *
     * @return the original distance unit
     */
    public DistanceUnit getDistanceUnit() {
        return this.distanceUnit;
    }

    /**
     * Returns the elapsed time.
     *
     * @return the elapsed time
     */
    public Time getTime() {
        return this.time;
    }

    /**
     * Returns the calculated speed in the requested distance and time units.
     *
     * @param requestedDistanceUnit the requested distance unit
     * @param requestedTimeUnit the requested time unit
     * @return the calculated speed in the requested units
     * @throws IllegalArgumentException if either requested unit is null
     */
    public double getPace(DistanceUnit requestedDistanceUnit,
                          TimeUnit requestedTimeUnit) {
        if (requestedDistanceUnit == null || requestedTimeUnit == null) {
            throw new IllegalArgumentException("Requested units cannot be null.");
        }

        double distanceInMetres =
                this.distance * getMetresPerUnit(this.distanceUnit);

        double timeInSeconds = this.time.getTotalSeconds();

        double metresPerSecond = distanceInMetres / timeInSeconds;

        return metresPerSecond
                * getSecondsPerUnit(requestedTimeUnit)
                / getMetresPerUnit(requestedDistanceUnit);
    }

    /**
     * Returns the number of metres represented by one unit
     * of the specified distance measurement.
     *
     * @param unit the distance unit
     * @return the conversion factor to metres
     */
    private double getMetresPerUnit(DistanceUnit unit) {
        switch (unit) {
            case METRES:
                return 1.0;
            case KILOMETRES:
                return 1000.0;
            case MILES:
                return 1609.344;
            default:
                throw new IllegalArgumentException("Unsupported distance unit.");
        }
    }

    /**
     * Returns the number of seconds represented by one unit
     * of the specified time measurement.
     *
     * @param unit the time unit
     * @return the conversion factor to seconds
     */
    private double getSecondsPerUnit(TimeUnit unit) {
        switch (unit) {
            case SECONDS:
                return 1.0;
            case MINUTES:
                return 60.0;
            case HOURS:
                return 3600.0;
            default:
                throw new IllegalArgumentException("Unsupported time unit.");
        }
    }
}
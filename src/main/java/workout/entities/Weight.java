package workout.entities;

/**
 * Represents a weight measurement and the unit in which it was entered.
 * Supports retrieving the measurement in kilograms or pounds.
 */
public class Weight {
    /**
     * Represents the available units for measuring weight.
     */
    public enum WeightUnit {
        KILOGRAMS,
        POUNDS
    }

    private static final double KG_TO_LB = 2.2046226218;

    private final double value;
    private final WeightUnit unit;

    /**
     * Creates a Weight with the specified value and unit.
     *
     * @param value the numerical weight entered by the user
     * @param unit the unit used for the measurement
     * @throws IllegalArgumentException if the value is negative,
     *         not finite, or the unit is null
     */
    public Weight(double value, WeightUnit unit) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Invalid weight value.");
        }

        if (unit == null) {
            throw new IllegalArgumentException("Weight unit cannot be null.");
        }

        this.value = value;
        this.unit = unit;
    }

    /**
     * Returns the weight in the requested unit.
     *
     * @param requestedUnit the unit in which the weight is requested
     * @return the weight converted to the requested unit, if necessary
     * @throws IllegalArgumentException if the requested unit is null
     */
    public double getWeight(WeightUnit requestedUnit) {
        if (requestedUnit == null) {
            throw new IllegalArgumentException("Requested unit cannot be null.");
        }

        double convertedWeight;

        if (this.unit == requestedUnit) {
            //If the value is already in the form of the requested unit.
            convertedWeight = this.value;
        } else if (requestedUnit == WeightUnit.KILOGRAMS) {
            //Converting from kgs to lbs.
            convertedWeight = this.value / KG_TO_LB;
        } else {
            //Converting from lbs to kgs.
            convertedWeight = this.value * KG_TO_LB;
        }

        return Math.round(convertedWeight * 100.0) / 100.0;
    }

    /**
     * Returns the weight in the requested unit as a string
     * formatted to two decimal places.
     *
     * @param requestedUnit the unit in which the weight is requested
     * @return the formatted weight with two decimal places
     */
    public String getFormattedWeight(WeightUnit requestedUnit) {
        return String.format("%.2f", getWeight(requestedUnit));
    }

    /**
     * Returns the unit in which the weight was originally entered.
     *
     * @return the original weight unit
     */
    public WeightUnit getUnit() {
        return this.unit;
    }

    /**
     * Returns the original numerical weight value.
     *
     * @return the original weight value
     */
    public double getValue() {
        return this.value;
    }
}
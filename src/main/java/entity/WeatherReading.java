package entity;

import java.util.Objects;

/** Current conditions independent of a particular service's weather codes or response format. */
public final class WeatherReading {
    public enum Condition {
        CLEAR, CLOUDY, FOG, RAIN, SNOW, THUNDERSTORM, UNKNOWN
    }

    private final Condition condition;
    private final double celsius;

    public WeatherReading(Condition condition, double celsius) {
        this.condition = Objects.requireNonNull(condition);
        if (!Double.isFinite(celsius)) {
            throw new IllegalArgumentException("Temperature must be finite");
        }
        this.celsius = celsius;
    }

    public Condition getCondition() {
        return condition;
    }

    public double getCelsius() {
        return celsius;
    }
}

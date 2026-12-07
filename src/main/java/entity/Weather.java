package entity;

/**
 * One day's weather in Toronto: what the sky is doing and the day's low
 * and high temperature.
 *
 * Build it with {@link #of}, which applies the README's override: a day
 * colder than -15 °C or hotter than 30 °C counts as EXTREME_TEMP whatever
 * the sky is doing.
 */
public final class Weather {

    /** Below this low, the day is extreme. */
    public static final double EXTREME_COLD_C = -15.0;
    /** Above this high, the day is extreme. */
    public static final double EXTREME_HEAT_C = 30.0;

    private final WeatherCondition condition;
    private final double lowC;
    private final double highC;

    private Weather(WeatherCondition condition, double lowC, double highC) {
        this.condition = condition;
        this.lowC = lowC;
        this.highC = highC;
    }

    /**
     * @param sky   the condition the forecast gives (clear, cloudy, rain or snow)
     * @param lowC  the day's lowest temperature in °C
     * @param highC the day's highest temperature in °C
     */
    public static Weather of(WeatherCondition sky, double lowC, double highC) {
        WeatherCondition condition = sky;
        if (lowC < EXTREME_COLD_C || highC > EXTREME_HEAT_C) {
            condition = WeatherCondition.EXTREME_TEMP;
        }
        return new Weather(condition, lowC, highC);
    }

    public WeatherCondition getCondition() {
        return condition;
    }

    public double getLowC() {
        return lowC;
    }

    public double getHighC() {
        return highC;
    }

    public double getDifficulty() {
        return condition.getDifficulty();
    }

    public double getEnergyLossMultiplier() {
        return condition.getEnergyLossMultiplier();
    }

    /** True if this weather closes the building for the day. */
    public boolean closes(Location location) {
        return condition.isBad() && location.isClosedInBadWeather();
    }

    /** For the player, e.g. "Rain, 3 to 11 °C". */
    public String describe() {
        return condition.getLabel() + ", " + Math.round(lowC) + " to " + Math.round(highC) + " °C";
    }

    @Override
    public String toString() {
        return describe();
    }
}

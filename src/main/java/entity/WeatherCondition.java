package entity;

/**
 * The kinds of weather the game knows about, with what each one does to
 * the day (see the weather table in the README).
 *
 * The difficulty multiplier makes challenges harder (Story 12), the
 * energy-loss multiplier makes walking cost more, and the worst weather
 * closes buildings that are marked closedInBadWeather (the Food Trucks).
 */
public enum WeatherCondition {

    CLEAR("Clear", 0.9, 1.0, false),
    CLOUDY("Cloudy", 1.0, 1.0, false),
    RAIN("Rain", 1.15, 1.2, false),
    SNOW("Snow", 1.3, 1.5, true),
    EXTREME_TEMP("Extreme temperature", 1.3, 1.5, true);

    private final String label;
    private final double difficulty;
    private final double energyLossMultiplier;
    private final boolean bad;

    WeatherCondition(String label, double difficulty, double energyLossMultiplier, boolean bad) {
        this.label = label;
        this.difficulty = difficulty;
        this.energyLossMultiplier = energyLossMultiplier;
        this.bad = bad;
    }

    /** How the condition is written for the player, e.g. "Rain". */
    public String getLabel() {
        return label;
    }

    public double getDifficulty() {
        return difficulty;
    }

    public double getEnergyLossMultiplier() {
        return energyLossMultiplier;
    }

    /** True for the weather that closes the buildings marked closedInBadWeather. */
    public boolean isBad() {
        return bad;
    }
}

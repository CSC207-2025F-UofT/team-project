package use_case.new_game;

import java.util.List;

/**
 * What the presenter needs to show a freshly started game. Plain values
 * only, so the GameState entity never leaks into the interface adapter layer.
 */
public class NewGameOutputData {

    private final int day;
    private final int totalDays;
    private final int energy;
    private final int sanity;
    private final int academicSurvival;
    private final int money;
    private final int remainingTimeBlocks;
    private final List<String> forecast;
    private final String weatherNotice;

    /** A new game with no weather (used by tests written before Story 9). */
    public NewGameOutputData(int day, int totalDays, int energy, int sanity,
                             int academicSurvival, int money, int remainingTimeBlocks) {
        this(day, totalDays, energy, sanity, academicSurvival, money, remainingTimeBlocks,
                List.of(), null);
    }

    /**
     * @param forecast      the week's weather in words, today first, e.g. "Rain, 3 to 11 °C"
     * @param weatherNotice a message for the player when the real forecast
     *                      could not be fetched, or null when it was
     */
    public NewGameOutputData(int day, int totalDays, int energy, int sanity,
                             int academicSurvival, int money, int remainingTimeBlocks,
                             List<String> forecast, String weatherNotice) {
        this.day = day;
        this.totalDays = totalDays;
        this.energy = energy;
        this.sanity = sanity;
        this.academicSurvival = academicSurvival;
        this.money = money;
        this.remainingTimeBlocks = remainingTimeBlocks;
        this.forecast = List.copyOf(forecast);
        this.weatherNotice = weatherNotice;
    }

    public int getDay() {
        return day;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public int getEnergy() {
        return energy;
    }

    public int getSanity() {
        return sanity;
    }

    public int getAcademicSurvival() {
        return academicSurvival;
    }

    public int getMoney() {
        return money;
    }

    public int getRemainingTimeBlocks() {
        return remainingTimeBlocks;
    }

    /** The week's weather in words, today first. Empty if the game has none. */
    public List<String> getForecast() {
        return forecast;
    }

    /** Why the weather is an estimate, or null if it is the real forecast. */
    public String getWeatherNotice() {
        return weatherNotice;
    }
}

package interface_adapter.hud;

import java.util.List;

/**
 * What the stats panel shows: the day and the four stats.
 * Mutable on purpose (like the login lab's state classes): presenters build
 * a new one or copy and change it, then set it on the HudViewModel.
 */
public class HudState {

    /** What the weather line shows when a game has no weather for the day. */
    public static final String NO_WEATHER = "–";

    private int day;
    private int totalDays;
    private int energy;
    private int sanity;
    private int academicSurvival;
    private int money;
    private int remainingTimeBlocks;
    /** The week's weather in words; day N is entry N - 1. Set by New Game and Load. */
    private List<String> forecast = List.of();
    /** Shown under the weather when it is made up, or null. */
    private String weatherNotice;

    public HudState() {
    }

    /** Copy constructor, so presenters can change a copy instead of the live state. */
    public HudState(HudState copy) {
        this.day = copy.day;
        this.totalDays = copy.totalDays;
        this.energy = copy.energy;
        this.sanity = copy.sanity;
        this.academicSurvival = copy.academicSurvival;
        this.money = copy.money;
        this.remainingTimeBlocks = copy.remainingTimeBlocks;
        this.forecast = copy.forecast;
        this.weatherNotice = copy.weatherNotice;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(int totalDays) {
        this.totalDays = totalDays;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public int getSanity() {
        return sanity;
    }

    public void setSanity(int sanity) {
        this.sanity = sanity;
    }

    public int getAcademicSurvival() {
        return academicSurvival;
    }

    public void setAcademicSurvival(int academicSurvival) {
        this.academicSurvival = academicSurvival;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getRemainingTimeBlocks(){
        return remainingTimeBlocks;
    }

    public void setRemainingTimeBlocks(int remainingTimeBlocks){
        this.remainingTimeBlocks = remainingTimeBlocks;
    }

    public List<String> getForecast() {
        return forecast;
    }

    public void setForecast(List<String> forecast) {
        this.forecast = List.copyOf(forecast);
    }

    /** Today's weather in words, or "–" if this game has none for today. */
    public String getTodayWeather() {
        if (day < 1 || day > forecast.size()) {
            return NO_WEATHER;
        }
        return forecast.get(day - 1);
    }

    public String getWeatherNotice() {
        return weatherNotice;
    }

    public void setWeatherNotice(String weatherNotice) {
        this.weatherNotice = weatherNotice;
    }
}

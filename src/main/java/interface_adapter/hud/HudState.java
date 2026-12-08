package interface_adapter.hud;

import java.util.List;

/**
 * What the stats panel shows: the day, the weather, the four stats and
 * how the player is feeling about them.
 * Mutable on purpose (like the login lab's state classes): presenters build
 * a new one or copy and change it, then set it on the HudViewModel.
 */
public class HudState {

    /** What the weather line shows when a game has no weather for the day. */
    public static final String NO_WEATHER = "–";

    /** At this value or lower a stat is nearly gone, and it shows on the player's face. */
    public static final int LOW_STAT = 30;
    /** With Energy and Sanity at this value or higher the player is doing well. */
    public static final int GOOD_STAT = 70;
    /** The Academic Survival that wins the week. */
    public static final int PASSING_ACADEMIC = 60;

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

    public int getRemainingTimeBlocks() {
        return remainingTimeBlocks;
    }

    public void setRemainingTimeBlocks(int remainingTimeBlocks) {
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

    /**
     * How the player is feeling, for the face next to the stats. A stat
     * that is nearly gone decides it, and if more than one is, the
     * lowest wins, because that is the one about to lose the game.
     */
    public Mood getMood() {
        int lowest = Math.min(energy, Math.min(sanity, academicSurvival));
        if (lowest <= LOW_STAT) {
            if (lowest == energy) {
                return Mood.WORN_OUT;
            }
            if (lowest == sanity) {
                return Mood.FRAZZLED;
            }
            return Mood.WORRIED;
        }
        if (energy >= GOOD_STAT && sanity >= GOOD_STAT && academicSurvival >= PASSING_ACADEMIC) {
            return Mood.CHEERFUL;
        }
        return Mood.OKAY;
    }

    /** One short line in the player's own voice that goes with their mood. */
    public String getThought() {
        Mood mood = getMood();
        if (mood == Mood.WORN_OUT) {
            return "I could fall asleep standing up.";
        }
        if (mood == Mood.FRAZZLED) {
            return "Everything is fine. Everything is fine.";
        }
        if (mood == Mood.WORRIED) {
            return "I really have to study.";
        }
        if (mood == Mood.CHEERFUL) {
            return "I've got this.";
        }
        return "One thing at a time.";
    }

    public String getWeatherNotice() {
        return weatherNotice;
    }

    public void setWeatherNotice(String weatherNotice) {
        this.weatherNotice = weatherNotice;
    }
}

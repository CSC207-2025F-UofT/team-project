package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Everything about one game in progress. apply(Outcome) is the single place
 * where an action changes the game, so every rule (clamping, losing, time
 * blocks and the end of the day) is written exactly once.
 */
public class GameState {

    public static final int TOTAL_DAYS = 7;
    public static final String START_LOCATION_ID = "residence";
    public static final int TIME_BLOCK_PER_DAY = 3;
    /** Energy it costs to walk to another building, before weather. */
    public static final int BASE_TRAVEL_ENERGY = 5;
    /** Buffs can never make a challenge easier than this. */
    public static final double MIN_DIFFICULTY = 0.5;

    private final UUID runId;
    private int day;
    private final Player player;
    private String currentLocationId;
    private GameStatus status;
    private int remainingTimeBlocks;
    private final Inventory inventory;
    private final Set<String> pickedUpToday;
    private final List<Buff> activeBuffs = new ArrayList<>();
    private final List<EventRecord> eventLog;
    private final List<DaySummary> daySummaries;
    /** The week's weather; day N uses entry N - 1. Empty for games saved before Story 9. */
    private final List<Weather> forecast = new ArrayList<Weather>();
    /** The day the player last sat a midterm, or 0 if they never have (Story 13). */
    private int midtermSatOnDay;

    public GameState(int day, Player player, String currentLocationId) {
        this(UUID.randomUUID(), day, player, currentLocationId, GameStatus.IN_PROGRESS);
    }

    public GameState(UUID runId, int day, Player player, String currentLocationId, GameStatus status) {
        this(runId, day, player, currentLocationId, status, TIME_BLOCK_PER_DAY);
    }

    public GameState(UUID runId, int day, Player player, String currentLocationId, GameStatus status, int remainingTimeBlocks) {
        this(runId, day, player, currentLocationId, status, remainingTimeBlocks,
                new Inventory(), new HashSet<String>(), new ArrayList<EventRecord>(),
                new ArrayList<DaySummary>());
    }

    public GameState(UUID runId, int day, Player player, String currentLocationId, GameStatus status,
                     int remainingTimeBlocks, Inventory inventory, Set<String> pickedUpToday) {
        this(runId, day, player, currentLocationId, status, remainingTimeBlocks, inventory,
                pickedUpToday, new ArrayList<EventRecord>(), new ArrayList<DaySummary>());
    }

    public GameState(UUID runId, int day, Player player, String currentLocationId, GameStatus status,
                     int remainingTimeBlocks, Inventory inventory, Set<String> pickedUpToday,
                     List<EventRecord> eventLog, List<DaySummary> daySummaries) {
        this.runId = runId;
        this.day = day;
        this.player = player;
        this.currentLocationId = currentLocationId;
        this.status = status;
        this.remainingTimeBlocks = remainingTimeBlocks;
        this.inventory = inventory == null ? new Inventory() : inventory;
        this.pickedUpToday = pickedUpToday == null ? new HashSet<String>() : new HashSet<>(pickedUpToday);
        this.eventLog = eventLog == null ? new ArrayList<EventRecord>() : new ArrayList<>(eventLog);
        this.daySummaries = daySummaries == null ? new ArrayList<DaySummary>() : new ArrayList<>(daySummaries);
    }

    /** A new game: Day 1, starting stats, at the Residence. */
    public static GameState startNew() {
        return new GameState(1, Player.createNew(), START_LOCATION_ID);
    }

    /**
     * Applies an action's result to the game and returns the new status:
     * the stat changes, items gained and lost, a move to another building
     * and the time blocks used. Using the day's last time block starts the
     * next day.
     */
    public GameStatus apply(Outcome outcome) {
        if (status == GameStatus.WON || status == GameStatus.LOST) {
            return status;
        }
        player.applyEffects(outcome.getEffects());
        eventLog.add(new EventRecord(day, outcome.getSource(), outcome.getMessage(), outcome.getEffects()));
        inventory.addAll(outcome.getItemsGained());
        for (String itemId : outcome.getItemsLost()) {
            inventory.remove(itemId);
        }
        if (outcome.getNewLocationId() != null) {
            currentLocationId = outcome.getNewLocationId();
        }
        if (player.isOutOfStat()) {
            status = GameStatus.LOST;
            recordDaySummary();
            return status;
        }
        remainingTimeBlocks = Math.max(0, remainingTimeBlocks - outcome.getTimeBlocksUsed());
        if (remainingTimeBlocks == 0) {
            return startNextDay();
        }
        return status;
    }

    /**
     * Ends today: the player sleeps (+20 Energy) and wakes up at the
     * Residence on the next day. After the last day the week is over, and
     * Academic Survival decides whether it was won or lost.
     */
    public GameStatus startNextDay() {
        if (status != GameStatus.IN_PROGRESS) {
            return status;
        }

        if (player.isOutOfStat()) {
            status = GameStatus.LOST;
            return status;
        }

        player.applyEffects(new StatEffects(20, 0, 0 , 0));
        recordDaySummary();
        eventLog.add(new EventRecord(day, "end_day", "You ended the day and recovered 20 Energy.",
                new StatEffects(20, 0, 0, 0)));

        if (day >= TOTAL_DAYS) {
            if (player.getAcademicSurvival() >= 60) {
                status = GameStatus.WON;
            }else {
                status = GameStatus.LOST;
            }
            return status;
        }

        day++;
        remainingTimeBlocks = TIME_BLOCK_PER_DAY;
        currentLocationId = START_LOCATION_ID;
        pickedUpToday.clear();

        return status;
    }

    public int getDay() {
        return day;
    }

    public UUID getRunId() {
        return runId;
    }

    public Player getPlayer() {
        return player;
    }

    public String getCurrentLocationId() {
        return currentLocationId;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getRemainingTimeBlocks() {return remainingTimeBlocks;}

    public Inventory getInventory() { return inventory; }

    public Set<String> getPickedUpToday() {
        return Collections.unmodifiableSet(pickedUpToday);
    }

    public void markPickedUpToday(String itemId) { pickedUpToday.add(itemId); }

    public List<EventRecord> getEventLog() {
        return Collections.unmodifiableList(eventLog);
    }

    public List<DaySummary> getDaySummaries() {
        return Collections.unmodifiableList(daySummaries);
    }

    /** Remembers how today ended, for the transcript. A day is only recorded once. */
    private void recordDaySummary() {
        for (DaySummary summary : daySummaries) {
            if (summary.day() == day) {
                return;
            }
        }
        // With no forecast for today, DaySummary writes a dash instead.
        Weather weather = getWeatherToday();
        String weatherText = weather == null ? null : weather.describe();
        daySummaries.add(new DaySummary(day, weatherText, player.getEnergy(), player.getSanity(),
                player.getAcademicSurvival(), player.getMoney()));
    }

    /**
     * Sets the week's weather. Called once when a game starts (with the
     * forecast fetched then) and when a saved game is loaded.
     */
    public void setForecast(List<Weather> forecast) {
        this.forecast.clear();
        if (forecast != null) {
            this.forecast.addAll(forecast);
        }
    }

    public List<Weather> getForecast() {
        return Collections.unmodifiableList(forecast);
    }

    /**
     * @return today's weather, or null if this game has no forecast for
     *         today (a game saved before Story 9). With no weather every
     *         rule behaves like a normal cloudy day.
     */
    public Weather getWeatherToday() {
        if (day < 1 || day > forecast.size()) {
            return null;
        }
        return forecast.get(day - 1);
    }

    /**
     * Why a building can't be visited today, for the player to read, or
     * null if it is open. Checks the building's open days first, then
     * today's weather.
     */
    public String closedReason(Location location) {
        String reason = location.closedReason(day);
        if (reason != null) {
            return reason;
        }
        Weather weather = getWeatherToday();
        if (weather != null && weather.closes(location)) {
            return location.getName() + " is closed today because of the weather ("
                    + weather.getCondition().getLabel().toLowerCase() + ").";
        }
        return null;
    }

    /**
     * True if the player has already sat the midterm today. There is one
     * midterm per exam day, so this is what stops them sitting it twice.
     * It needs no reset at the end of the day: once the day number moves
     * on, the remembered day no longer matches.
     */
    public boolean hasSatMidtermToday() {
        return midtermSatOnDay == day;
    }

    /** Remembers that today's midterm has been sat. */
    public void markMidtermSat() {
        midtermSatOnDay = day;
    }

    public int getMidtermSatOnDay() {
        return midtermSatOnDay;
    }

    /** Used when a saved game is loaded. */
    public void setMidtermSatOnDay(int midtermSatOnDay) {
        this.midtermSatOnDay = midtermSatOnDay;
    }

    /** Energy it costs to walk to another building today: 5, scaled by the weather. */
    public int travelEnergyCost() {
        Weather weather = getWeatherToday();
        if (weather == null) {
            return BASE_TRAVEL_ENERGY;
        }
        return (int) Math.round(BASE_TRAVEL_ENERGY * weather.getEnergyLossMultiplier());
    }

    /**
     * How hard a challenge of this kind is today (1.0 is normal): the
     * weather's difficulty, changed by any buff the player has ready for
     * this kind of challenge (never below {@link #MIN_DIFFICULTY}).
     */
    public double effectiveDifficulty(String challengeKind) {
        Weather weather = getWeatherToday();
        double difficulty = weather == null ? 1.0 : weather.getDifficulty();
        difficulty += getBuffModifier(challengeKind);
        return Math.max(MIN_DIFFICULTY, difficulty);
    }

    /** Adds a temporary gameplay buff. */
    public void addBuff(Buff buff) {
        activeBuffs.add(buff);
    }

    /** Returns the active gameplay buffs. */
    public List<Buff> getActiveBuffs() {
        return Collections.unmodifiableList(activeBuffs);
    }

    /** Returns the total difficulty modifier for an activity. */
    public double getBuffModifier(String kind) {
        double modifier = 0.0;

        for (Buff buff : activeBuffs) {
            if (buff.getKind().equals(kind)) {
                modifier += buff.getDifficultyModifier();
            }
        }

        return modifier;
    }

    /** Removes buffs after the corresponding activity is completed. */
    public void consumeBuffs(String kind) {
        activeBuffs.removeIf(buff -> buff.getKind().equals(kind));
    }
}

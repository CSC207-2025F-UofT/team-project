package use_case.don_note;

import entity.GameState;
import entity.GameStatus;
import entity.Location;
import entity.Player;
import entity.Weather;
import use_case.GameStateDataAccessInterface;
import use_case.LocationDataAccessInterface;

import java.util.function.Supplier;

/**
 * The note Sam, the residence don, leaves on the game screen (Story 16).
 *
 * It is one or two sentences about what matters most right now, so the
 * player hears it from a person and does not have to work it out from
 * the numbers. In order of importance:
 *
 *   1. a stat that is nearly gone, because at 0 the week is over;
 *   2. the week nearly being over with Academic Survival under the pass mark;
 *   3. otherwise, today: a greeting, what is open or closed, and what
 *      the weather does to a walk.
 *
 * Nothing in the game changes here. The interactor only reads.
 */
public class DonNoteInteractor implements DonNoteInputBoundary {

    /** At this value or lower a stat gets a warning. */
    public static final int LOW_STAT = 30;
    /** The Academic Survival that wins the week. */
    public static final int PASS_MARK = 60;
    /** From this day on, the don reminds the player about the pass mark. */
    public static final int FIRST_WARNING_DAY = 6;
    /** What the don calls a player whose name is not known. */
    public static final String NAME_WHEN_UNKNOWN = "you";

    private final GameStateDataAccessInterface gameStateDataAccess;
    private final LocationDataAccessInterface locationDataAccess;
    private final DonNoteOutputBoundary presenter;
    private final Supplier<String> username;

    /**
     * @param username gives the username of whoever is logged in, or null if nobody is
     */
    public DonNoteInteractor(GameStateDataAccessInterface gameStateDataAccess,
                             LocationDataAccessInterface locationDataAccess,
                             DonNoteOutputBoundary presenter, Supplier<String> username) {
        this.gameStateDataAccess = gameStateDataAccess;
        this.locationDataAccess = locationDataAccess;
        this.presenter = presenter;
        this.username = username;
    }

    @Override
    public void lookAround() {
        GameState game = gameStateDataAccess.getGameState();
        // With no game, or a game that is over, the don has nothing to add.
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            presenter.prepareNoteView(new DonNoteOutputData("", false));
            return;
        }

        String warning = findWarning(game);
        if (warning != null) {
            presenter.prepareNoteView(new DonNoteOutputData(warning, true));
            return;
        }
        presenter.prepareNoteView(new DonNoteOutputData(describeToday(game), false));
    }

    /** The one thing the player has to hear right now, or null if all is well enough. */
    private String findWarning(GameState game) {
        Player player = game.getPlayer();
        int energy = player.getEnergy();
        int sanity = player.getSanity();
        int academic = player.getAcademicSurvival();

        // The lowest stat is the one closest to ending the week.
        int lowest = Math.min(energy, Math.min(sanity, academic));
        if (lowest <= LOW_STAT) {
            if (lowest == energy) {
                return "You look wiped, " + name() + ". A walk costs " + game.travelEnergyCost()
                        + " Energy today, so do not wander. Use something from your bag,"
                        + " or press End Day and get some sleep.";
            }
            if (lowest == sanity) {
                return "You are fraying at the edges, " + name() + ". If your Sanity hits 0 the week"
                        + " is over, so skip anything that could go badly and find someone kind to talk to.";
            }
            return "Your Academic Survival is nearly gone, " + name() + ". At 0 the week is over,"
                    + " so find somewhere to study before you do anything else.";
        }

        if (game.getDay() >= FIRST_WARNING_DAY && academic < PASS_MARK) {
            int daysLeft = GameState.TOTAL_DAYS - game.getDay() + 1;
            String days = daysLeft == 1 ? "This is your last day" : "You have " + daysLeft + " days left";
            return days + " and your Academic Survival is at " + academic + ". You need " + PASS_MARK
                    + " by the end of Day " + GameState.TOTAL_DAYS + ", " + name() + ". Go and study.";
        }
        return null;
    }

    /** A greeting, then what is different about today. */
    private String describeToday(GameState game) {
        int day = game.getDay();
        String note;
        if (day == 1) {
            note = "Morning, " + name() + "! Day 1. Have a look around campus and find your feet.";
        } else if (day == GameState.TOTAL_DAYS) {
            note = "Last day, " + name() + ". Finish strong.";
        } else {
            note = "Morning, " + name() + ". Day " + day + " of " + GameState.TOTAL_DAYS + ".";
        }

        for (Location location : locationDataAccess.getAllLocations()) {
            // A building that is open on fewer than half the days is worth
            // pointing out when it is open; any other, when it is shut.
            int openDays = location.getOpenDays().size();
            boolean rarelyOpen = openDays > 0 && openDays * 2 < GameState.TOTAL_DAYS;
            if (game.closedReason(location) == null) {
                if (rarelyOpen) {
                    note = note + " " + location.getName() + " is open today, which does not happen often.";
                }
            } else if (location.isOpenOn(day)) {
                // It would be open today, so it must be the weather that closed it.
                note = note + " The weather has closed " + location.getName() + " today.";
            } else if (!rarelyOpen) {
                note = note + " " + location.getName() + " is closed today.";
            }
        }

        Weather weather = game.getWeatherToday();
        if (game.travelEnergyCost() > GameState.BASE_TRAVEL_ENERGY) {
            note = note + " Every walk costs " + game.travelEnergyCost()
                    + " Energy in this weather, so plan your route.";
        } else if (weather != null && weather.getDifficulty() < 1.0) {
            note = note + " It is a clear day, so everything is a little easier.";
        }
        return note;
    }

    private String name() {
        String name = username.get();
        if (name == null || name.trim().isEmpty()) {
            return NAME_WHEN_UNKNOWN;
        }
        return name;
    }
}

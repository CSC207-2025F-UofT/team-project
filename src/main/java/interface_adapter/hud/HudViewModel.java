package interface_adapter.hud;

import interface_adapter.ViewModel;

/**
 * The shared heads-up display (day and stats) shown on every in-game
 * screen. Any presenter whose use case changes stats updates this one view
 * model, so StatsPanel never needs to know which use case ran.
 */
public class HudViewModel extends ViewModel<HudState> {

    /** Fired with a message when something went wrong; the game shows it in a popup. */
    public static final String ERROR_PROPERTY = "error";

    public HudViewModel() {
        super("hud");
        setState(new HudState());
    }

    /** Shows the four stats after an action, keeping the day and the weather. */
    public void showStats(int energy, int sanity, int academicSurvival, int money) {
        HudState state = new HudState(getState());
        state.setEnergy(energy);
        state.setSanity(sanity);
        state.setAcademicSurvival(academicSurvival);
        state.setMoney(money);
        setState(state);
        firePropertyChanged();
    }

    /** Shows the four stats after an action that may also have used time or ended the day. */
    public void showStats(int day, int remainingTimeBlocks, int energy, int sanity,
                          int academicSurvival, int money) {
        HudState state = new HudState(getState());
        state.setDay(day);
        state.setRemainingTimeBlocks(remainingTimeBlocks);
        state.setEnergy(energy);
        state.setSanity(sanity);
        state.setAcademicSurvival(academicSurvival);
        state.setMoney(money);
        setState(state);
        firePropertyChanged();
    }

    /** Asks the game to show an error popup. */
    public void showError(String message) {
        firePropertyChanged(ERROR_PROPERTY, message);
    }
}

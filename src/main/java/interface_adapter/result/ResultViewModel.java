package interface_adapter.result;

import entity.GameStatus;
import interface_adapter.ViewModel;

/** The view model behind the win or lose screen. */
public class ResultViewModel extends ViewModel<ResultState> {

    public ResultViewModel() {
        super("result");
        setState(new ResultState());
    }

    /**
     * Fills in the result screen for a game that has just been won or
     * lost. Every presenter that can end the game uses this, so the
     * screen reads the same whichever action ended it.
     *
     * @param lastEvent what ended the game, e.g. a character's last reply;
     *                  empty if there is nothing to add
     */
    public void showFinishedGame(GameStatus status, int energy, int sanity, int academicSurvival,
                                 String lastEvent) {
        ResultState state = ResultState.forFinishedGame(status, energy, sanity, academicSurvival);
        state.setLastEvent(lastEvent);
        setState(state);
        firePropertyChanged();
    }
}

package interface_adapter.game_running;

import use_case.load_question.LoadQuestionOutputBoundary;
import use_case.load_question.LoadQuestionOutputData;

/**
 * The Presenter for the Load Question Use Case.
 */
public class LoadQuestionPresenter implements LoadQuestionOutputBoundary {
    private final GameRunningViewModel gameRunningViewModel;

    public LoadQuestionPresenter(GameRunningViewModel gameRunningViewModel) {
        this.gameRunningViewModel = gameRunningViewModel;
    }

    /**
     * The method that is called when the use case is executed successfully.
     * @param outputData The output data from this use case
     */
    @Override
    public void prepareSuccessView(LoadQuestionOutputData outputData) {
        // On success, update the GameRunningViewModel's state
        final GameRunningState state = gameRunningViewModel.getState();

        state.setQuestionText(outputData.getQuestionText());
        state.setAnswerCount(outputData.getAnswerCount());
        state.setAnswerPoints(outputData.getAnswerPoints());

        gameRunningViewModel.notifyStateChanged();
    }

    /**
     * The method that is called when the use case encounters an error.
     * @param errorMessage The error the use case encountered
     */
    @Override
    public void prepareFailView(String errorMessage) {
        // On failure, alert the GameRunningViewModel by setting an error message
        final GameRunningState state = gameRunningViewModel.getState();
        state.setLoadQuestionError(errorMessage);
        gameRunningViewModel.notifyStateChanged();
    }
}

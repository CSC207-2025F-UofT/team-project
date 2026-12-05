package interface_adapter.game_running;

import interface_adapter.ViewManagerModel;
import use_case.question_input.QuestionInputOutputBoundary;
import use_case.question_input.QuestionInputOutputData;

/**
 * The Presenter for the Question Input Use Case.
 */
public class QuestionInputPresenter implements QuestionInputOutputBoundary {
    private final GameRunningViewModel gameRunningViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the Question Input Presenter.
     * @param viewManagerModel the model that controls which screen is shown
     * @param gameRunningViewModel the view model for the game running screen
     */
    public QuestionInputPresenter(ViewManagerModel viewManagerModel, GameRunningViewModel gameRunningViewModel) {
        this.gameRunningViewModel = gameRunningViewModel;
        this.viewManagerModel = viewManagerModel;
    }
    /**
     * Prepares the success view for the Question input Use Case.
     * @param outputData the output data
     */
    public void prepareSuccessView(QuestionInputOutputData outputData) {
        // This is so that the views null check in GameRunningView actually gets logged and stops invalid guesses
        final GameRunningState state = gameRunningViewModel.getState();
        state.setQuestionInputError(null);
        String teamName = outputData.getTeamName();
        String question =  outputData.getQuestionText();
        String guess = outputData.getGuess();
        boolean correct = outputData.getCorrectAnswer();
        int pointsAwarded = outputData.getPointsAwarded();
        int playerAnswerIndex = outputData.getPlayerAnswerIndex();

        if (!correct) {
            state.setWrongGuessMessage("X - Answer is not in the survey");
        }
        else {
            // otherwise it carries over.
            state.setWrongGuessMessage(null);
        }
        state.setPointsAwarded(pointsAwarded);
        state.setActiveTeam(teamName);
        state.setCorrect(correct);
        state.setGuess(guess);
        state.setQuestionText(question); // TODO: I don't think this line needs to be here but I didn't want to remove it just in case
        if (playerAnswerIndex != -1) {
            state.setCorrectPlayerAnswer(playerAnswerIndex, guess);
        }

        gameRunningViewModel.notifyStateChanged();
    }

    /**
     * Prepares the failure view for the Question input Use Case.
     * @param errorMessage the explanation of the failure
     */
    public void prepareFailView(String errorMessage) {
        gameRunningViewModel.getState().setQuestionInputError(errorMessage);
        gameRunningViewModel.notifyStateChanged();
    }
}

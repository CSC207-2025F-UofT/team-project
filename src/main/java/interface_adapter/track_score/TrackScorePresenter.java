package interface_adapter.track_score;

import use_case.track_score.TrackScoreOutputBoundary;
import use_case.track_score.TrackScoreOutputData;
import interface_adapter.game_running.GameRunningState;
import interface_adapter.game_running.GameRunningViewModel;

/**
 * The Presenter for the Track Score use case.
 */

public class TrackScorePresenter implements TrackScoreOutputBoundary {
    private final GameRunningViewModel gameRunningViewModel;

    public TrackScorePresenter(GameRunningViewModel gameRunningViewModel) {
        this.gameRunningViewModel = gameRunningViewModel;
    }

    @Override
    public void prepareSuccessView(TrackScoreOutputData outputData) {
        final GameRunningState state = gameRunningViewModel.getState();
        state.setTeam1Name(outputData.getTeamOneName());
        state.setTeam1Score(outputData.getTeamOneScore());
        state.setTeam2Name(outputData.getTeamTwoName());
        state.setTeam2Score(outputData.getTeamTwoScore());
        gameRunningViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final GameRunningState state = gameRunningViewModel.getState();
        state.setScoreError(errorMessage);
        gameRunningViewModel.notifyStateChanged();
    }
}


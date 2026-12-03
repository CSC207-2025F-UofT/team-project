package interface_adapter.AttentionTest;

import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinState;
import interface_adapter.Loggedin.LoggedinViewModel;
import use_case.AttentionTest.AttentionTestOutputBoundary;
import use_case.AttentionTest.AttentionTestOutputData;

/**
 * The Presenter for the Attention Test Use Case.
 */

public class AttentionTestPresenter implements AttentionTestOutputBoundary {

    private final AttentionTestViewModel attentionTestViewModel;
    private final ViewManagerModel viewManagerModel;
    private final LoggedinViewModel loggedInViewModel;

    public AttentionTestPresenter(AttentionTestViewModel attentionTestViewModel, ViewManagerModel viewManagerModel,
                                  LoggedinViewModel loggedInViewModel) {
        this.attentionTestViewModel = attentionTestViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
    }

    @Override
    public void prepareTestView(AttentionTestOutputData outputData) {
        AttentionTestState state = attentionTestViewModel.getState();

        state.setUsername(outputData.getUsername());

        state.setScore(outputData.getScore());
        state.setMissedTargets(outputData.getMissedTargets());
        state.setFalseTargets(outputData.getFalseTargets());

        state.setActiveSlot(-1);
        state.setTargetVisible(false);

        attentionTestViewModel.setState(state);
        attentionTestViewModel.notifyStateChanged();
    }

    @Override
    public void showRound(AttentionTestOutputData outputData) {
        AttentionTestState state = attentionTestViewModel.getState();

        state.setActiveSlot(outputData.getActiveSlotPosition());
        state.setTarget(outputData.isGoTarget());
        state.setTargetVisible(outputData.isTargetVisible());

        attentionTestViewModel.setState(state);
        attentionTestViewModel.notifyStateChanged();
    }

    @Override
    public void hideTargets() {
        AttentionTestState state = attentionTestViewModel.getState();

        state.setTargetVisible(false);
        state.setActiveSlot(-1);

        attentionTestViewModel.setState(state);
        attentionTestViewModel.notifyStateChanged();
    }

    @Override
    public void updateScore(AttentionTestOutputData outputData) {
        AttentionTestState state = attentionTestViewModel.getState();

        // Updating for each round score
        state.setScore(outputData.getScore());
        state.setMissedTargets(outputData.getMissedTargets());
        state.setFalseTargets(outputData.getFalseTargets());
        attentionTestViewModel.setState(state);
        attentionTestViewModel.notifyStateChanged();

    }

    @Override
    public void prepareSuccessView(AttentionTestOutputData outputData) {
        AttentionTestState state = attentionTestViewModel.getState();

        state.setGameState(AttentionTestGameState.ATTENTION_TEST_RESULTS);

        // Final scores
        state.setScore(outputData.getScore());
        state.setMissedTargets(outputData.getMissedTargets());
        state.setFalseTargets(outputData.getFalseTargets());

        state.setTargetVisible(false);
        state.setActiveSlot(-1);
        attentionTestViewModel.setState(state);
        attentionTestViewModel.notifyStateChanged();

        viewManagerModel.setState(state.getGameState().toString());
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareChangeToHomeView(String outputData) {

        final LoggedinState mainMenuState = loggedInViewModel.getState();
        // send user's username
        mainMenuState.setUsername(outputData);

        this.loggedInViewModel.setState(mainMenuState);
        this.loggedInViewModel.notifyStateChanged();

        // and clear everything from the testSelectionViewModel's state
        this.attentionTestViewModel.setState(new AttentionTestState());
        this.attentionTestViewModel.notifyStateChanged();

        // switch to the AttentionTestViewModel in view
        this.viewManagerModel.setState(loggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();

    }

}

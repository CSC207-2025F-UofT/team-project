package interface_adapter.MemoryTest;

import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinState;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.TestSelection.TestSelectionState;
import use_case.MemoryTest.MemoryTestOutputBoundary;
import use_case.MemoryTest.MemoryTestOutputData;

import java.util.List;

/**
 * The Presenter for the Memory Test Use Case.
 */

public class MemoryTestPresenter implements MemoryTestOutputBoundary {

    private final MemoryTestViewModel memoryTestViewModel;
    private final ViewManagerModel viewManagerModel;
    private final LoggedinViewModel loggedInViewModel;

    public MemoryTestPresenter(MemoryTestViewModel memoryTestViewModel, ViewManagerModel viewManagerModel,
                               LoggedinViewModel loggedInViewModel) {
        this.memoryTestViewModel = memoryTestViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
    }

    @Override
    public void prepareMemorizationView(List<String> words) {
        MemoryTestState state = memoryTestViewModel.getState();

        state.setSelectedWords(words);
        state.setScore(0);
        state.setTotalWords(words.size());

        memoryTestViewModel.setState(state);
        memoryTestViewModel.notifyStateChanged();

        // Switch to the Memory Test screen
        viewManagerModel.setState(state.getGameState().toString());
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void updateTimer(int seconds) {
        MemoryTestState state = memoryTestViewModel.getState();
        state.setRemainingSeconds(seconds);
        memoryTestViewModel.setState(state);
        memoryTestViewModel.notifyStateChanged();
    }

    @Override
    public void prepareAnsweringView() {
        MemoryTestState state = memoryTestViewModel.getState();
        state.setGameState(MemoryTestGameState.ANSWER);

        memoryTestViewModel.setState(state);

        viewManagerModel.setState(state.getGameState().toString());
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void updateSubmittedAnswers(List<String> submittedAnswers) {

        MemoryTestState state = memoryTestViewModel.getState();

        state.setSubmittedAnswers(submittedAnswers);

        memoryTestViewModel.setState(state);
        memoryTestViewModel.notifyStateChanged();
    }

    @Override
    public void prepareResultsView(MemoryTestOutputData outputData) {
        MemoryTestState state = memoryTestViewModel.getState();

        state.setGameState(MemoryTestGameState.MEMORY_TEST_RESULTS);

        state.setUsername(outputData.getUsername());
        state.setScore(outputData.getScore());
        state.setTotalWords(outputData.getTotalWords());
        state.setCorrectWords(outputData.getCorrectWords());
        state.setMissedWords(outputData.getMissedWords());

        memoryTestViewModel.setState(state);
        memoryTestViewModel.notifyStateChanged();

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
        this.memoryTestViewModel.setState(new MemoryTestState());
        this.memoryTestViewModel.notifyStateChanged();

        // switch to the AttentionTestViewModel in view
        this.viewManagerModel.setState(loggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}

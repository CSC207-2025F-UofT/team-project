package interface_adapter.daily_scramble;

import use_case.load_scramble.LoadScrambleOutputBoundary;
import use_case.load_scramble.LoadScrambleOutputData;
import use_case.submit_solve.SubmitSolveOutputBoundary;
import use_case.submit_solve.SubmitSolveOutputData;
import interface_adapter.TimeFormatter;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;

/** Converts results from both daily scramble use cases into DailyScrambleState for the view. */
public class DailyScramblePresenter implements LoadScrambleOutputBoundary, SubmitSolveOutputBoundary {

    private final DailyScrambleViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public DailyScramblePresenter(DailyScrambleViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareScrambleView(LoadScrambleOutputData outputData) {
        DailyScrambleState state = viewModel.getState();
        state.setStatus(DailyScrambleState.Status.READY_TO_SOLVE);
        state.setPuzzleType(outputData.getPuzzleType());
        state.setScrambleText(outputData.getScrambleText());
        state.setSolveTimeText("");
        state.setErrorMsg("");
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareAlreadySolvedView(LoadScrambleOutputData outputData) {
        DailyScrambleState state = viewModel.getState();
        state.setStatus(DailyScrambleState.Status.ALREADY_SOLVED);
        state.setPuzzleType(outputData.getPuzzleType());
        state.setScrambleText(outputData.getScrambleText());
        state.setSolveTimeText(TimeFormatter.format(outputData.getPreviousSolveTime()));
        state.setErrorMsg("");
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareSuccessView(SubmitSolveOutputData outputData) {
        DailyScrambleState state = viewModel.getState();
        state.setStatus(DailyScrambleState.Status.SOLVE_SAVED);
        state.setPuzzleType(outputData.getPuzzleType());
        state.setSolveTimeText(TimeFormatter.format(outputData.getSolveTime()));
        state.setErrorMsg("");
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        DailyScrambleState state = viewModel.getState();
        state.setStatus(DailyScrambleState.Status.ERROR);
        state.setErrorMsg(errorMessage);
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void switchToDailyScrambleView() {
        viewModel.setState(new DailyScrambleState());
        viewModel.firePropertyChanged();
        viewManagerModel.setActiveView(DailyScrambleViewModel.VIEW_NAME);
    }

    @Override
    public void switchToLoggedInView() {
        viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME);
    }

}

package interface_adapter.past_times;

import interface_adapter.TimeFormatter;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.view_past_times.ViewPastTimesOutputBoundary;
import use_case.view_past_times.ViewPastTimesOutputData;

import java.util.ArrayList;
import java.util.List;

/** Converts the view-past-times result into PastTimesState for the view. */
public class PastTimesPresenter implements ViewPastTimesOutputBoundary {

    private final PastTimesViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public PastTimesPresenter(PastTimesViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ViewPastTimesOutputData outputData) {
        List<PastTimesState.Row> rows = new ArrayList<>();
        for (ViewPastTimesOutputData.Entry entry : outputData.getEntries()) {
            rows.add(new PastTimesState.Row(
                    entry.getDate().toString(),
                    TimeFormatter.format(entry.getSolveTime()),
                    entry.getScramble(),
                    entry.getSolveTime() / 1000.0));
        }

        PastTimesState state = viewModel.getState();
        state.setPuzzleType(outputData.getPuzzleType());
        state.setDateRange(outputData.getDateRange());
        state.setRows(rows);
        state.setErrorMsg("");
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        PastTimesState state = viewModel.getState();
        state.setRows(new ArrayList<>());
        state.setErrorMsg(errorMessage);
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void switchToPastTimesView() {
        viewModel.setState(new PastTimesState());
        viewModel.firePropertyChanged();
        viewManagerModel.setActiveView(PastTimesViewModel.VIEW_NAME);
    }

    @Override
    public void switchToLoggedInView() {
        viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME);
    }
}

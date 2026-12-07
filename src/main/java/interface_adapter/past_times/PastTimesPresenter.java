package interface_adapter.past_times;

import use_case.view_past_times.ViewPastTimesOutputBoundary;
import use_case.view_past_times.ViewPastTimesOutputData;

import java.util.ArrayList;
import java.util.List;

/** Converts the view-past-times result into PastTimesState for the view. */
public class PastTimesPresenter implements ViewPastTimesOutputBoundary {

    private final PastTimesViewModel viewModel;

    public PastTimesPresenter(PastTimesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewPastTimesOutputData outputData) {
        List<PastTimesState.Row> rows = new ArrayList<>();
        for (ViewPastTimesOutputData.Entry entry : outputData.getEntries()) {
            rows.add(new PastTimesState.Row(
                    entry.getDate().toString(),
                    formatTime(entry.getSolveTime()),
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

    /**
     * Formats a time in milliseconds, following WCA formatting (time truncated to hundredths):
     * eg: 14230 -> "14.23", 83456 -> "1:23.45".
     * Same as DailyScramblePresenter.formatTime; merge the two once both branches are in main.
     */
    static String formatTime(long millis) {
        long hundredthsTotal = millis / 10;
        long minutes = hundredthsTotal / 6000;
        long seconds = (hundredthsTotal / 100) % 60;
        long hundredths = hundredthsTotal % 100;
        if (minutes > 0) {
            return String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        }
        return String.format("%d.%02d", seconds, hundredths);
    }
}

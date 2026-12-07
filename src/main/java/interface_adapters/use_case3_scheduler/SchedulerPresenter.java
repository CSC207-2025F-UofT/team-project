package interface_adapters.use_case3_scheduler;

import interface_adapters.ViewModel;
import use_case.use_case3_scheduler.SchedulerBlockData;
import use_case.use_case3_scheduler.SchedulerOutputBoundary;
import use_case.use_case3_scheduler.SchedulerOutputData;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SchedulerPresenter implements SchedulerOutputBoundary {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ViewModel<SchedulerState> viewModel;

    public SchedulerPresenter(ViewModel<SchedulerState> viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SchedulerOutputData output) {
        List<String> rows = new ArrayList<>();
        for (SchedulerBlockData b : output.getBlocks()) {
            if (!b.isFixed()) {   // only list generated focus blocks; imported events are shown on the calendar
                rows.add(formatBlock(b));
            }
        }
        viewModel.setState(new SchedulerState(rows, output.getUnscheduledTaskTitles(),
                output.getStatusMessage(), null));
    }

    // displays the old SchedulerState but with an errorMessage added
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(viewModel.getState().withError(errorMessage));
    }

    // turns one block into a presentable String for screen, e.g. "Tue Dec 1  09:00-09:50  Essay"
    static String formatBlock(SchedulerBlockData b) {
        return b.getStart().format(DAY) + "  " + b.getStart().format(TIME) + "-"
                + b.getEnd().format(TIME) + "  " + b.getTitle();
    }
}
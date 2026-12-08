package interface_adapter.past_times;

import entity.PuzzleType;
import use_case.view_past_times.DateRange;
import use_case.view_past_times.ViewPastTimesInputBoundary;
import use_case.view_past_times.ViewPastTimesInputData;

/** Turns filter changes in the Past Times view into calls to the use case. */
public class PastTimesController {
    private final ViewPastTimesInputBoundary viewPastTimesInteractor;

    public PastTimesController(ViewPastTimesInputBoundary viewPastTimesInteractor) {
        this.viewPastTimesInteractor = viewPastTimesInteractor;
    }

    public void execute(PuzzleType puzzleType, DateRange dateRange) {
        viewPastTimesInteractor.execute(new ViewPastTimesInputData(puzzleType, dateRange));
    }

    public void switchToPastTimesView() {
        viewPastTimesInteractor.switchToPastTimesView();
    }

    public void switchToLoggedInView() {
        viewPastTimesInteractor.switchToLoggedInView();
    }
}

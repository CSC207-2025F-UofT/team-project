package use_case.view_past_times;

import entity.PastTimes;
import entity.PuzzleType;
import entity.Solve;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Loads the logged-in user's past solves, filtered by puzzle type and date range. */
public class ViewPastTimesInteractor implements ViewPastTimesInputBoundary {
    private final ViewPastTimesDataAccessInterface dataAccess;
    private final ViewPastTimesOutputBoundary presenter;
    private final Clock clock;

    public ViewPastTimesInteractor(ViewPastTimesDataAccessInterface dataAccess,
                                   ViewPastTimesOutputBoundary presenter,
                                   Clock clock) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.clock = clock;
    }

    @Override
    public void execute(ViewPastTimesInputData inputData) {
        String username = dataAccess.getCurrentUsername();
        if (username == null) {
            presenter.prepareFailView("You must be logged in to view past times.");
            return;
        }

        LocalDate today = LocalDate.now(clock);
        PastTimes pastTimes = new PastTimes(dataAccess.getSolvesByUser(username))
                .filter(inputData.getPuzzleType(), inputData.getDateRange().getStartDate(today));

        List<ViewPastTimesOutputData.Entry> entries = new ArrayList<>();
        for (Solve solve : pastTimes.getSolves()) {
            entries.add(new ViewPastTimesOutputData.Entry(
                    solve.getScramble().getDate(), solve.getSolveTime(), solve.getScramble().getMoves()));
        }

        presenter.prepareSuccessView(
                new ViewPastTimesOutputData(inputData.getPuzzleType(), inputData.getDateRange(), entries));
    }

    @Override
    public void switchToPastTimesView() {
        presenter.switchToPastTimesView();
        execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.ALL_TIME));
    }

    @Override
    public void switchToLoggedInView() {
        presenter.switchToLoggedInView();
    }
}

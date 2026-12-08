package use_case.view_past_times;

import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewPastTimesInteractorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private FakeDataAccess dataAccess;
    private RecordingPresenter presenter;
    private ViewPastTimesInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        dataAccess.currentUsername = "jae";
        presenter = new RecordingPresenter();
        interactor = new ViewPastTimesInteractor(dataAccess, presenter, FIXED_CLOCK);
    }

    private void addSolve(PuzzleType puzzleType, LocalDate date, long solveTime) {
        dataAccess.solves.add(new Solve("jae", new Scramble(puzzleType, date, "R U R' U'"), solveTime));
    }

    private List<LocalDate> outputDates() {
        List<LocalDate> dates = new ArrayList<>();
        for (ViewPastTimesOutputData.Entry entry : presenter.outputData.getEntries()) {
            dates.add(entry.getDate());
        }
        return dates;
    }

    @Test
    void notLoggedIn_fails() {
        dataAccess.currentUsername = null;

        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.ALL_TIME));

        assertEquals("fail", presenter.calledView);
        assertEquals("You must be logged in to view past times.", presenter.errorMessage);
    }

    @Test
    void noSolves_succeedsWithEmptyList() {
        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.ALL_TIME));

        assertEquals("success", presenter.calledView);
        assertTrue(presenter.outputData.getEntries().isEmpty());
        assertEquals(PuzzleType.THREE, presenter.outputData.getPuzzleType());
        assertEquals(DateRange.ALL_TIME, presenter.outputData.getDateRange());
    }

    @Test
    void onlySelectedPuzzleTypeIsReturned() {
        addSolve(PuzzleType.THREE, TODAY, 14230);
        addSolve(PuzzleType.TWO, TODAY, 3000);

        interactor.execute(new ViewPastTimesInputData(PuzzleType.TWO, DateRange.ALL_TIME));

        assertEquals(1, presenter.outputData.getEntries().size());
        assertEquals(3000, presenter.outputData.getEntries().get(0).getSolveTime());
    }

    @Test
    void last7Days_includesSixDaysAgoAndExcludesSevenDaysAgo() {
        addSolve(PuzzleType.THREE, TODAY.minusDays(7), 10000);
        addSolve(PuzzleType.THREE, TODAY.minusDays(6), 11000);
        addSolve(PuzzleType.THREE, TODAY, 12000);

        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.LAST_7_DAYS));

        assertEquals(List.of(TODAY.minusDays(6), TODAY), outputDates());
    }

    @Test
    void allTime_returnsEverySolveOfThatType() {
        addSolve(PuzzleType.THREE, TODAY.minusDays(1000), 10000);
        addSolve(PuzzleType.THREE, TODAY.minusDays(40), 11000);
        addSolve(PuzzleType.THREE, TODAY, 12000);

        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.ALL_TIME));

        assertEquals(3, presenter.outputData.getEntries().size());
    }

    @Test
    void entriesAreSortedOldestFirst() {
        addSolve(PuzzleType.THREE, TODAY, 12000);
        addSolve(PuzzleType.THREE, TODAY.minusDays(5), 10000);
        addSolve(PuzzleType.THREE, TODAY.minusDays(2), 11000);

        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.ALL_TIME));

        assertEquals(List.of(TODAY.minusDays(5), TODAY.minusDays(2), TODAY), outputDates());
    }

    @Test
    void entryHasDateTimeAndScramble() {
        addSolve(PuzzleType.THREE, TODAY.minusDays(3), 14230);

        interactor.execute(new ViewPastTimesInputData(PuzzleType.THREE, DateRange.LAST_30_DAYS));

        ViewPastTimesOutputData.Entry entry = presenter.outputData.getEntries().get(0);
        assertEquals(TODAY.minusDays(3), entry.getDate());
        assertEquals(14230, entry.getSolveTime());
        assertEquals("R U R' U'", entry.getScramble());
    }

    @Test
    void switchToPastTimesView_switchesThenLoadsDefaults() {
        addSolve(PuzzleType.TWO, TODAY, 3000);
        addSolve(PuzzleType.THREE, TODAY.minusDays(400), 14230);

        interactor.switchToPastTimesView();

        assertEquals(List.of("switchToPastTimes", "success"), presenter.calls);
        assertEquals(PuzzleType.THREE, presenter.outputData.getPuzzleType());
        assertEquals(DateRange.ALL_TIME, presenter.outputData.getDateRange());
        assertEquals(List.of(TODAY.minusDays(400)), outputDates());
    }

    @Test
    void switchToLoggedInView_tellsPresenter() {
        interactor.switchToLoggedInView();

        assertEquals(List.of("switchToLoggedIn"), presenter.calls);
    }

    private static class FakeDataAccess implements ViewPastTimesDataAccessInterface {
        String currentUsername;
        final List<Solve> solves = new ArrayList<>();

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }

        @Override
        public List<Solve> getSolvesByUser(String username) {
            List<Solve> matching = new ArrayList<>();
            for (Solve solve : solves) {
                if (solve.getUsername().equals(username)) {
                    matching.add(solve);
                }
            }
            return matching;
        }
    }

    private static class RecordingPresenter implements ViewPastTimesOutputBoundary {
        String calledView;
        ViewPastTimesOutputData outputData;
        String errorMessage;
        final List<String> calls = new ArrayList<>();

        @Override
        public void prepareSuccessView(ViewPastTimesOutputData outputData) {
            calledView = "success";
            calls.add("success");
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            calledView = "fail";
            calls.add("fail");
            this.errorMessage = errorMessage;
        }

        @Override
        public void switchToPastTimesView() {
            calls.add("switchToPastTimes");
        }

        @Override
        public void switchToLoggedInView() {
            calls.add("switchToLoggedIn");
        }
    }
}

package use_case.load_scramble;

import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DailyScrambleProvider;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LoadScrambleInteractorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private FakeDataAccess dataAccess;
    private RecordingPresenter presenter;
    private DailyScrambleProvider workingProvider;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        dataAccess.currentUsername = "tanish";
        presenter = new RecordingPresenter();
        // DailyScrambleProvider has a single method, so a lambda can implement it
        workingProvider = (puzzleType, date) -> new Scramble(puzzleType, date, "R U R' U'");
    }

    @Test
    void notSolvedToday_showsScramble() {
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("scramble", presenter.calledView);
        assertEquals(PuzzleType.THREE, presenter.outputData.getPuzzleType());
        assertEquals("R U R' U'", presenter.outputData.getScrambleText());
        assertEquals(LoadScrambleOutputData.NO_PREVIOUS_TIME, presenter.outputData.getPreviousSolveTime());
    }

    @Test
    void switchToDailyScrambleView_tellsPresenter() {
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.switchToDailyScrambleView();

        assertEquals("switchToDailyScramble", presenter.calledView);
    }

    @Test
    void switchToLoggedInView_tellsPresenter() {
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.switchToLoggedInView();

        assertEquals("switchToLoggedIn", presenter.calledView);
    }

    @Test
    void alreadySolvedToday_showsAlreadySolvedWithTime() {
        Scramble scramble = new Scramble(PuzzleType.THREE, TODAY, "F2 L2");
        dataAccess.solves.add(new Solve("tanish", scramble, 14230));
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("alreadySolved", presenter.calledView);
        assertEquals(14230, presenter.outputData.getPreviousSolveTime());
        assertEquals("F2 L2", presenter.outputData.getScrambleText());
    }

    @Test
    void solvedDifferentPuzzleToday_stillShowsScramble() {
        Scramble scramble = new Scramble(PuzzleType.TWO, TODAY, "R U");
        dataAccess.solves.add(new Solve("tanish", scramble, 5000));
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("scramble", presenter.calledView);
    }

    @Test
    void solvedSamePuzzleYesterday_stillShowsScramble() {
        Scramble scramble = new Scramble(PuzzleType.THREE, TODAY.minusDays(1), "R U");
        dataAccess.solves.add(new Solve("tanish", scramble, 5000));
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("scramble", presenter.calledView);
    }

    @Test
    void providerFails_showsFailView() {
        DailyScrambleProvider brokenProvider = (puzzleType, date) -> {
            throw new RuntimeException("Scramble generation failed");
        };
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, brokenProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("fail", presenter.calledView);
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void notLoggedIn_showsFailView() {
        dataAccess.currentUsername = null;
        LoadScrambleInteractor interactor =
                new LoadScrambleInteractor(dataAccess, workingProvider, presenter, FIXED_CLOCK);

        interactor.execute(new LoadScrambleInputData(PuzzleType.THREE));

        assertEquals("fail", presenter.calledView);
        assertNotNull(presenter.errorMessage);
    }

    /** storing in a list, rather than the DB */
    private static class FakeDataAccess implements LoadScrambleDataAccessInterface {
        String currentUsername;
        final List<Solve> solves = new ArrayList<>();

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }

        @Override
        public Solve getSolve(String username, PuzzleType puzzleType, LocalDate date) {
            for (Solve s : solves) {
                if (s.getUsername().equals(username)
                        && s.getScramble().getPuzzleType() == puzzleType
                        && s.getScramble().getDate().equals(date)) {
                    return s;
                }
            }
            return null;
        }
    }

    /** Records which presenter method the interactor called, and with what. */
    private static class RecordingPresenter implements LoadScrambleOutputBoundary {
        String calledView;
        LoadScrambleOutputData outputData;
        String errorMessage;

        @Override
        public void prepareScrambleView(LoadScrambleOutputData outputData) {
            calledView = "scramble";
            this.outputData = outputData;
        }

        @Override
        public void prepareAlreadySolvedView(LoadScrambleOutputData outputData) {
            calledView = "alreadySolved";
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            calledView = "fail";
            this.errorMessage = errorMessage;
        }

        @Override
        public void switchToDailyScrambleView() {
            calledView = "switchToDailyScramble";
        }

        @Override
        public void switchToLoggedInView() {
            calledView = "switchToLoggedIn";
        }
    }


}

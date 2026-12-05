package use_case.submit_solve;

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

class SubmitSolveInteractorTest {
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
        workingProvider = (puzzleType, date) -> new Scramble(puzzleType, date, "R U R' U'");
    }

    private SubmitSolveInteractor interactorWith(DailyScrambleProvider provider) {
        return new SubmitSolveInteractor(dataAccess, provider, presenter, FIXED_CLOCK);
    }

    @Test
    void validSolve_savesSolveAndShowsSuccess() {
        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 14230));

        assertEquals(1, dataAccess.solves.size());
        Solve saved = dataAccess.solves.get(0);
        assertEquals("tanish", saved.getUsername());
        assertEquals(14230, saved.getSolveTime());
        assertEquals(PuzzleType.THREE, saved.getScramble().getPuzzleType());
        assertEquals(TODAY, saved.getScramble().getDate());
        assertEquals("R U R' U'", saved.getScramble().getMoves());

        assertEquals("success", presenter.calledView);
        assertEquals(PuzzleType.THREE, presenter.outputData.getPuzzleType());
        assertEquals(14230, presenter.outputData.getSolveTime());
    }

    @Test
    void alreadySolvedToday_failsAndSavesNothing() {
        Scramble scramble = new Scramble(PuzzleType.THREE, TODAY, "F2 L2");
        dataAccess.solves.add(new Solve("tanish", scramble, 9000));

        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 14230));

        assertEquals("fail", presenter.calledView);
        assertEquals(1, dataAccess.solves.size());   // still only the original solve
        assertEquals(9000, dataAccess.solves.get(0).getSolveTime());
    }

    @Test
    void solvedDifferentPuzzleToday_stillSaves() {
        Scramble scramble = new Scramble(PuzzleType.TWO, TODAY, "R U");
        dataAccess.solves.add(new Solve("tanish", scramble, 5000));

        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 14230));

        assertEquals("success", presenter.calledView);
        assertEquals(2, dataAccess.solves.size());
    }

    @Test
    void zeroTime_failsAndSavesNothing() {
        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 0));

        assertEquals("fail", presenter.calledView);
        assertTrue(dataAccess.solves.isEmpty());
    }

    @Test
    void negativeTime_failsAndSavesNothing() {
        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, -500));

        assertEquals("fail", presenter.calledView);
        assertTrue(dataAccess.solves.isEmpty());
    }

    @Test
    void providerFails_failsAndSavesNothing() {
        DailyScrambleProvider brokenProvider = (puzzleType, date) -> {
            throw new RuntimeException("Scramble generation failed");
        };

        interactorWith(brokenProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 14230));

        assertEquals("fail", presenter.calledView);
        assertTrue(dataAccess.solves.isEmpty());
    }

    @Test
    void notLoggedIn_failsAndSavesNothing() {
        dataAccess.currentUsername = null;

        interactorWith(workingProvider).execute(new SubmitSolveInputData(PuzzleType.THREE, 14230));

        assertEquals("fail", presenter.calledView);
        assertNotNull(presenter.errorMessage);
        assertTrue(dataAccess.solves.isEmpty());
    }


    /** storing solves in temp list, not DB */
    private static class FakeDataAccess implements SubmitSolveDataAccessInterface {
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

        @Override
        public void save(Solve solve) {
            solves.add(solve);
        }
    }

    /** Records which presenter method the interactor called, and with what. */
    private static class RecordingPresenter implements SubmitSolveOutputBoundary {
        String calledView;
        SubmitSolveOutputData outputData;
        String errorMessage;

        @Override
        public void prepareSuccessView(SubmitSolveOutputData outputData) {
            calledView = "success";
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            calledView = "fail";
            this.errorMessage = errorMessage;
        }
    }
}
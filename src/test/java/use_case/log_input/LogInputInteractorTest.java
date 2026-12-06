package use_case.log_input;

import data_access.InMemoryDataAccessObject;
import entity.RoundRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LogInputInteractorTest {

    private InMemoryDataAccessObject dataAccessObject;

    @BeforeEach
    void setUp() {
        // Log input reads the teams off the board to work out who is winning, so they need to exist.
        dataAccessObject = new InMemoryDataAccessObject();
        dataAccessObject.setTeams("Red", "Blue");
    }

    /**
     * A presenter that fails the test if the use case fails, and remembers the last output it was given.
     */
    private static class SuccessPresenter implements LogInputOutputBoundary {
        LogInputOutputData lastOutput = null;

        @Override
        public void prepareSuccessView(LogInputOutputData outputData) {
            lastOutput = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            fail("Use case failure is unexpected: " + errorMessage);
        }
    }

    @Test
    void firstGuessStartsRoundOneTest() {
        SuccessPresenter presenter = new SuccessPresenter();
        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, presenter);

        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Apple", true, 30));

        assertNotNull(presenter.lastOutput);
        assertEquals(1, presenter.lastOutput.getRoundNumber());
        assertEquals("Red", presenter.lastOutput.getTeam());
        assertEquals("Name a fruit", presenter.lastOutput.getQuestionText());
        assertEquals("Apple", presenter.lastOutput.getGuess());
        assertTrue(presenter.lastOutput.isCorrect());
        assertEquals(30, presenter.lastOutput.getPointsAwarded());

        RoundRecord round = dataAccessObject.getCurrentRoundRecord();
        assertNotNull(round);
        assertEquals(1, round.getGuesses().size());
    }

    @Test
    void sameQuestionStaysInSameRoundTest() {
        SuccessPresenter presenter = new SuccessPresenter();
        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, presenter);

        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Apple", true, 30));
        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Car", false, 0));

        assertEquals(1, presenter.lastOutput.getRoundNumber());
        assertEquals(2, dataAccessObject.getCurrentRoundRecord().getGuesses().size());
    }

    @Test
    void newQuestionStartsNewRoundTest() {
        SuccessPresenter presenter = new SuccessPresenter();
        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, presenter);

        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Apple", true, 30));
        interactor.execute(new LogInputInputData("Blue", "Name a colour", "Green", true, 20));

        assertEquals(2, presenter.lastOutput.getRoundNumber());
        RoundRecord round = dataAccessObject.getCurrentRoundRecord();
        assertEquals("Name a colour", round.getQuestionText());
        assertEquals(1, round.getGuesses().size());
    }

    @Test
    void winningTeamIsReportedTest() {
        // Points are added to the team by question input, not log input, so add them by hand here.
        dataAccessObject.getCurrentBoard().getTeam1().addPoints(30);

        SuccessPresenter presenter = new SuccessPresenter();
        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, presenter);

        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Apple", true, 30));

        assertEquals("Red", presenter.lastOutput.getWinningTeam());
        assertEquals("Blue", presenter.lastOutput.getLosingTeam());
    }

    @Test
    void tieReportsNoWinnerTest() {
        SuccessPresenter presenter = new SuccessPresenter();
        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, presenter);

        interactor.execute(new LogInputInputData("Red", "Name a fruit", "Car", false, 0));

        assertEquals("", presenter.lastOutput.getWinningTeam());
        assertEquals("", presenter.lastOutput.getLosingTeam());
    }

    @Test
    void failureNullTeamNameTest() {
        final String[] error = {null};
        LogInputOutputBoundary failurePresenter = new LogInputOutputBoundary() {
            @Override
            public void prepareSuccessView(LogInputOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                error[0] = errorMessage;
            }
        };

        LogInputInputBoundary interactor = new LogInputInteractor(dataAccessObject, failurePresenter);
        interactor.execute(new LogInputInputData(null, "Name a fruit", "Apple", true, 30));

        assertEquals("TeamName or Question text is null", error[0]);
        // Nothing should have been logged.
        assertNull(dataAccessObject.getCurrentRoundRecord());
    }
}

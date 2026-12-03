package use_case.finish_round;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.AnswerCity;
import entity.City;
import entity.Player;
import entity.Round;
import org.junit.jupiter.api.Test;

class FinishRoundInteractorTest {

    private static class FakeDataAccess implements FinishRoundDataAccessInterface {
        private Player player;
        private boolean saveFails;

        FakeDataAccess(Player player) {
            this.player = player;
        }

        @Override
        public Player get(String username) {
            return player != null && player.getName().equals(username) ? player : null;
        }

        @Override
        public void save(Player player) {
            if (saveFails) {
                throw new RuntimeException("Save failed");
            }
            this.player = player;
        }
    }

    private static class RecordingPresenter implements FinishRoundOutputBoundary {
        FinishRoundOutputData success;
        int successCount;

        @Override
        public void prepareSuccessView(FinishRoundOutputData outputData) {
            success = outputData;
            successCount++;
        }
    }

    @Test
    void finishedWinningRoundUpdatesPlayerAndPresentsSuccess() {
        Player player = new Player("ingrid");
        FakeDataAccess dataAccess = new FakeDataAccess(player);
        RecordingPresenter presenter = new RecordingPresenter();
        Round round = new Round(
                new AnswerCity("New York", "Statue of Liberty", 40.71, -74.0));

        // A correct guess ends the round as a win.
        round.addGuess(round.getTarget());
        round.endRound(true);

        FinishRoundInteractor interactor =
                new FinishRoundInteractor(dataAccess, presenter);

        interactor.execute(new FinishRoundInputData("ingrid", round, "New York"));

        assertEquals(1, presenter.successCount);
        assertEquals("ingrid", presenter.success.getUsername());
        assertTrue(presenter.success.isWon());
        assertEquals("New York", presenter.success.getCorrectAnswer());
        assertTrue(presenter.success.getPointsChange() > 0);
        assertEquals(player.getPoints(), presenter.success.getTotalPoints());
        assertEquals(player.getCurrentStreak(), presenter.success.getStreak());
        assertTrue(presenter.success.isSaved());
    }

    @Test
    void saveFailureStillPresentsSuccessWithSavedFalse() {
        Player player = new Player("ingrid");
        FakeDataAccess dataAccess = new FakeDataAccess(player);
        dataAccess.saveFails = true;
        RecordingPresenter presenter = new RecordingPresenter();
        Round round = new Round(
                new AnswerCity("New York", "Statue of Liberty", 40.71, -74.0));

        // incorrect guess
        round.addGuess(new City("Phoenix", 33.4484, -112.074));
        round.endRound(false);

        FinishRoundInteractor interactor =
                new FinishRoundInteractor(dataAccess, presenter);

        interactor.execute(new FinishRoundInputData("ingrid", round, "New York"));

        assertEquals(1, presenter.successCount);
        assertFalse(presenter.success.isSaved());
    }
}
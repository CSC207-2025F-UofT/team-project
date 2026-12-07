package interface_adapter.result;

import entity.GameStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultStateTest {

    @Test
    void aWonGameShowsTheWinMessage() {
        ResultState state = ResultState.forFinishedGame(GameStatus.WON, 80, 70, 65);

        assertTrue(state.isWon());
        assertEquals(ResultState.WON_TEXT, state.getMessage());
    }

    @Test
    void aLossWithAStatAtZeroSaysSo() {
        assertEquals(ResultState.STAT_ZERO_TEXT,
                ResultState.forFinishedGame(GameStatus.LOST, 0, 70, 65).getMessage());
        assertEquals(ResultState.STAT_ZERO_TEXT,
                ResultState.forFinishedGame(GameStatus.LOST, 80, 0, 65).getMessage());
        assertEquals(ResultState.STAT_ZERO_TEXT,
                ResultState.forFinishedGame(GameStatus.LOST, 80, 70, 0).getMessage());
    }

    @Test
    void anyOtherLossIsTheEndOfWeekAcademicCheck() {
        ResultState state = ResultState.forFinishedGame(GameStatus.LOST, 80, 70, 59);

        assertFalse(state.isWon());
        assertEquals(ResultState.LOW_ACADEMIC_TEXT, state.getMessage());
    }

    @Test
    void theDonHasALastWordForEveryWayAGameCanEnd() {
        assertEquals(ResultState.WON_DON_LINE,
                ResultState.forFinishedGame(GameStatus.WON, 80, 70, 65).getDonLine());
        assertEquals(ResultState.STAT_ZERO_DON_LINE,
                ResultState.forFinishedGame(GameStatus.LOST, 0, 70, 65).getDonLine());
        assertEquals(ResultState.LOW_ACADEMIC_DON_LINE,
                ResultState.forFinishedGame(GameStatus.LOST, 80, 70, 59).getDonLine());
    }

    @Test
    void beforeAnyGameHasFinishedTheDonSaysNothing() {
        assertEquals("", new ResultState().getDonLine());
    }
}

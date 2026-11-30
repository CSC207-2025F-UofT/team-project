package use_case.welcome;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import use_case.start_round.StartRoundInputBoundary;
import use_case.welcomeMenu.WelcomeInteractor;
import use_case.welcomeMenu.WelcomeOutputBoundary;

class WelcomeInteractorTest {

    private static final String ROUND_STARTED = "round started";
    private static final String VIEW_PREPARED = "game view prepared";

    /**
     * Both fakes write to one shared log, so the tests can check what happened
     * and in which order.
     */
    private final List<String> events = new ArrayList<>();

    private final StartRoundInputBoundary fakeStartRound = () -> events.add(ROUND_STARTED);

    private final WelcomeOutputBoundary fakePresenter = () -> events.add(VIEW_PREPARED);

    private WelcomeInteractor newInteractor() {
        return new WelcomeInteractor(fakePresenter, fakeStartRound);
    }

    @Test
    void startGameStartsExactlyOneRound() {
        newInteractor().startGame();

        assertEquals(1, events.stream().filter(ROUND_STARTED::equals).count());
    }

    @Test
    void startGameSwitchesToGameViewExactlyOnce() {
        newInteractor().startGame();

        assertEquals(1, events.stream().filter(VIEW_PREPARED::equals).count());
    }

    @Test
    void roundStartsBeforeTheViewSwitches() {
        newInteractor().startGame();

        // Otherwise the game screen would appear before its image and attempts are filled in.
        assertEquals(List.of(ROUND_STARTED, VIEW_PREPARED), events);
    }
}
package interface_adapter.game_flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.AnswerCity;
import entity.Round;
import interface_adapter.ViewManagerModel;
import interface_adapter.check_stats.CheckStatsController;
import interface_adapter.check_stats.CheckStatsViewModel;
import interface_adapter.finish_round.FinishRoundController;
import interface_adapter.finish_round.FinishRoundViewModel;
import interface_adapter.start_round.StartRoundController;
import interface_adapter.welcomeMenu.WelcomeViewModel;
import use_case.finish_round.FinishRoundInputData;

class GameFlowMediatorTest {

    /** What the fake use cases were asked to do, in order. */
    private final List<String> calls = new ArrayList<>();
    private FinishRoundInputData finishRoundInput;

    private ViewManagerModel viewManagerModel;
    private GameMediator mediator;

    @BeforeEach
    void setUp() {
        viewManagerModel = new ViewManagerModel();
        final WelcomeViewModel welcomeViewModel = new WelcomeViewModel();
        welcomeViewModel.getState().setUsername("nikola");

        mediator = new GameFlowMediator(viewManagerModel, welcomeViewModel,
                new StartRoundController(() -> calls.add("start round")),
                new FinishRoundController(inputData -> {
                    calls.add("finish round");
                    finishRoundInput = inputData;
                }),
                new CheckStatsController(inputData -> {
                    calls.add("check stats for " + inputData.getUsername());
                    // The real presenter switches to the stats screen
                    viewManagerModel.setState(CheckStatsViewModel.VIEW_NAME);
                }));
    }

    @Test
    void playRequestedOnlyStartsARound() {
        mediator.playRequested();

        assertEquals(List.of("start round"), calls);
    }

    @Test
    void roundFinishedRunsFinishRoundForTheCurrentPlayer() {
        final Round round = new Round(new AnswerCity("Paris", "Eiffel Tower", 48.86, 2.29));

        mediator.roundFinished(round, "Paris");

        assertEquals(List.of("finish round"), calls);
        assertEquals("nikola", finishRoundInput.getUsername());
        assertSame(round, finishRoundInput.getRound());
        assertEquals("Paris", finishRoundInput.getCorrectAnswer());
    }

    @Test
    void statsOpenedFromTheResultScreenCloseBackToIt() {
        viewManagerModel.setState(FinishRoundViewModel.VIEW_NAME);

        mediator.statsRequested();
        assertEquals(List.of("check stats for nikola"), calls);
        assertEquals(CheckStatsViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());

        mediator.statsClosed();
        assertEquals(FinishRoundViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void statsOpenedFromTheMenuCloseBackToIt() {
        viewManagerModel.setState(WelcomeViewModel.VIEW_NAME);

        mediator.statsRequested();
        mediator.statsClosed();

        assertEquals(WelcomeViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
    }

    @Test
    void menuRequestedShowsTheMainMenuAndNotifiesTheViewManager() {
        viewManagerModel.setState(FinishRoundViewModel.VIEW_NAME);
        final List<String> shown = new ArrayList<>();
        viewManagerModel.addListener(() -> shown.add(viewManagerModel.getCurrentViewName()));

        mediator.menuRequested();

        assertEquals(List.of(WelcomeViewModel.VIEW_NAME), shown);
        assertEquals(List.of(), calls);
    }
}

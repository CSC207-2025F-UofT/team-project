package interface_adapters.candle_game;

import interface_adapters.menu_bar.NavigationBarViewModel;
import use_case.candle_game.CandleGameOutputData;
import use_case.candle_game.CandleGameOutputBoundary;
import view.ViewNames;
import interface_adapters.ViewManagerModel;

import java.util.ArrayList;
import java.util.List;


public class CandleGamePresenter implements CandleGameOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final NavigationBarViewModel navigationBarViewModel;
    private final CandleGameViewModel candleGameViewModel;

    public CandleGamePresenter(ViewManagerModel viewManagerModel, NavigationBarViewModel navigationBarViewModel, CandleGameViewModel candleGameViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.navigationBarViewModel = navigationBarViewModel;
        this.candleGameViewModel = candleGameViewModel;
    }

    @Override
    public void prepareGameView(CandleGameOutputData outputData) {
        // each time game is opened we want to start a new game instead of continuing the previous one
        // to this method will initialize the game each time it got called by interactor
        int attemptsRemaining = outputData.getMaxTries() - outputData.getAttemptedTries(); // 10 tries
        String gameCondition = outputData.getGameCondition().name(); // game condition is ON_GOING
        List<String> feedback = new ArrayList<>();
        List<List<String>> pastGuesses = new ArrayList<>();
        List<List<String>> pastFeedback = new ArrayList<>();
        candleGameViewModel.setCandleFeedback(feedback);
        candleGameViewModel.setPastGuesses(pastGuesses);
        candleGameViewModel.setPastFeedback(pastFeedback);
        candleGameViewModel.setAttemptsRemaining(attemptsRemaining);
        candleGameViewModel.setGameCondition(gameCondition);
        candleGameViewModel.notifyStateChanged();

        viewManagerModel.setState(ViewNames.GAME);
        viewManagerModel.notifyViewChanged();

    }

    @Override
    public void prepareBreakView() { // when User pressed to the quit button
        navigationBarViewModel.getState().setCurrentViewName(ViewNames.HOME); // Updates navigation bar
        navigationBarViewModel.notifyStateChanged();
        viewManagerModel.setState(ViewNames.HOME); // take user to the home page
        viewManagerModel.notifyViewChanged(); // let view model know

    }

    @Override
    public void prepareFocusView() { // when time is over
        viewManagerModel.setState(ViewNames.HOME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareInstructionsView() {
        // view opens its own instruction window right now

    }

    ;




}

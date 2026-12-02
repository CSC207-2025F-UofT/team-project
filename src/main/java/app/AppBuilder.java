package app;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import data_access.LlmOpponentDataAccessObject;
import entity.strategy.BotStrategyFactory;
import interface_adapter.calculate_equity.CalculateEquityController;
import interface_adapter.calculate_equity.CalculateEquityPresenter;
import interface_adapter.calculate_equity.CalculateEquityViewModel;
import interface_adapter.calculate_equity.RandomCards;
import use_case.calculate_equity.CalculateEquityInteractor;
import use_case.opponent_action.OpponentActionDecisionDataAccessInterface;
import view.BotSettingsView;
import view.EquityView;
import view.GameTableView;
import view.ViewManager;

/** Connects each team screen to the same running game. */
public class AppBuilder {
    private static final Path DATA_DIRECTORY = Path.of("data");
    private static final String HISTORY_FILE = "hand_history.json";
    private static final String PROFILE_FILE = "bot_profile.json";

    public static ViewManager createApplication() {
        return createApplication(DATA_DIRECTORY, new LlmOpponentDataAccessObject());
    }

    public static ViewManager createApplication(Path dataDirectory, OpponentActionDecisionDataAccessInterface decisions) {
        PokerSession session = new PokerSession(dataDirectory.resolve(HISTORY_FILE),
                dataDirectory.resolve(PROFILE_FILE), decisions);
        ViewManager screens = new ViewManager();
        screens.addScreen("Play", createTable(session));
        screens.addScreen("Opponent Settings", createSettingsView(session, decisions), session.configureBot::load);
        screens.addScreen("Chance of Winning", createEquityView());
        return screens;
    }

    private static BotSettingsView createSettingsView(PokerSession session,
            OpponentActionDecisionDataAccessInterface decisions) {
        List<String> styles = BotStrategyFactory.styleNames();
        if (decisions instanceof LlmOpponentDataAccessObject) {
            LlmOpponentDataAccessObject llm = (LlmOpponentDataAccessObject) decisions;
            return new BotSettingsView(session.configureBot, session.settingsModel, styles,
                    llm::setSessionApiKey, llm::clearSessionApiKey, llm::rememberApiKey, llm::forgetApiKey);
        }
        return new BotSettingsView(session.configureBot, session.settingsModel, styles);
    }

    public static GameTableView createTable() {
        return createTable(DATA_DIRECTORY.resolve(HISTORY_FILE), new LlmOpponentDataAccessObject());
    }

    /** Creates a standalone table using the supplied history file and opponent. */
    public static GameTableView createTable(Path historyFile, OpponentActionDecisionDataAccessInterface decisions) {
        return createTable(new PokerSession(historyFile, historyFile.resolveSibling(PROFILE_FILE), decisions));
    }

    private static GameTableView createTable(PokerSession session) {
        return new GameTableView(session.tableModel, session.startHand, session.playerAction, session.opponentAction);
    }

    /**
     * Creates the chance-of-winning screen and connects it to its use case. It
     * needs nothing from the game being played, so it does not use the session.
     */
    public static EquityView createEquityView() {
        CalculateEquityViewModel model = new CalculateEquityViewModel();
        CalculateEquityInteractor interactor = new CalculateEquityInteractor(new CalculateEquityPresenter(model));
        return new EquityView(model, new CalculateEquityController(interactor), new RandomCards(new Random()));
    }
}

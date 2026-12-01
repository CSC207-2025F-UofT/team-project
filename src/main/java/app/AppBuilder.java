package app;

import java.nio.file.Path;
import java.util.List;

import data_access.LlmOpponentDataAccessObject;
import entity.strategy.BotStrategyFactory;
import interface_adapter.configure_bot.OpponentProviderSettings;
import use_case.opponent_action.OpponentActionDecisionDataAccessInterface;
import view.BotSettingsView;
import view.GameTableView;
import view.ViewManager;

/** Connects each team screen to the same running game. */
public class AppBuilder {
    private static final Path DATA_DIRECTORY = Path.of("data");
    private static final String HISTORY_FILE = "hand_history.json";
    private static final String PROFILE_FILE = "bot_profile.json";

    public static ViewManager createApplication() {
        return createApplication(DATA_DIRECTORY, new LlmOpponentProviders(DATA_DIRECTORY));
    }

    public static ViewManager createApplication(Path dataDirectory, OpponentActionDecisionDataAccessInterface decisions) {
        PokerSession session = new PokerSession(dataDirectory.resolve(HISTORY_FILE),
                dataDirectory.resolve(PROFILE_FILE), decisions);
        ViewManager screens = new ViewManager();
        screens.addScreen("Play", createTable(session));
        screens.addScreen("Opponent Settings", createSettingsView(session, decisions), session.configureBot::load);
        return screens;
    }

    private static BotSettingsView createSettingsView(PokerSession session,
            OpponentActionDecisionDataAccessInterface decisions) {
        List<String> styles = BotStrategyFactory.styleNames();
        if (decisions instanceof OpponentProviderSettings) {
            return new BotSettingsView(session.configureBot, session.settingsModel, styles,
                    (OpponentProviderSettings) decisions);
        }
        if (decisions instanceof LlmOpponentDataAccessObject) {
            return new BotSettingsView(session.configureBot, session.settingsModel, styles,
                    new LlmOpponentProviders(null, List.of((LlmOpponentDataAccessObject) decisions)));
        }
        return new BotSettingsView(session.configureBot, session.settingsModel, styles);
    }

    public static GameTableView createTable() {
        return createTable(DATA_DIRECTORY.resolve(HISTORY_FILE), new LlmOpponentProviders(DATA_DIRECTORY));
    }

    /** Creates a standalone table using the supplied history file and opponent. */
    public static GameTableView createTable(Path historyFile, OpponentActionDecisionDataAccessInterface decisions) {
        return createTable(new PokerSession(historyFile, historyFile.resolveSibling(PROFILE_FILE), decisions));
    }

    private static GameTableView createTable(PokerSession session) {
        return new GameTableView(session.tableModel, session.startHand, session.playerAction, session.opponentAction);
    }
}

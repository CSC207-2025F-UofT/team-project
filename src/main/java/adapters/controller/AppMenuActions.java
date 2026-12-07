package adapters.controller;

import adapters.presenter.GamePresenter;

import java.util.Objects;

public class AppMenuActions implements MenuActions {

    private final HostGameController hostController;
    private final JoinGameController joinController;
    private final StartGameController startController;
    private final EndTurnController endTurnController;
    private final EndGameController endGameController;
    private final SaveLoadController saveLoadController;
    private final GamePresenter presenter;
    private final Runnable onShowRules;
    private final Runnable onQuit;

    private String hostName;
    private String guestName;

    public AppMenuActions(HostGameController hostController,
                          JoinGameController joinController,
                          StartGameController startController,
                          EndTurnController endTurnController,
                          EndGameController endGameController,
                          SaveLoadController saveLoadController,
                          GamePresenter presenter,
                          Runnable onShowRules,
                          Runnable onQuit) {
        this.hostController = Objects.requireNonNull(hostController);
        this.joinController = Objects.requireNonNull(joinController);
        this.startController = Objects.requireNonNull(startController);
        this.endTurnController = Objects.requireNonNull(endTurnController);
        this.endGameController = Objects.requireNonNull(endGameController);
        this.saveLoadController = Objects.requireNonNull(saveLoadController);
        this.presenter = Objects.requireNonNull(presenter);
        this.onShowRules = Objects.requireNonNull(onShowRules);
        this.onQuit = Objects.requireNonNull(onQuit);
        presenter.setOnOpponentJoined(this::onOpponentJoined);
    }

    @Override
    public void saveGame(String slotName) {
        saveLoadController.onSaveResultClicked(slotName);
    }

    @Override
    public void showRules() {
        onShowRules.run();
    }

    @Override
    public void quit() {
        onQuit.run();
    }

    @Override
    public void hostGame(String nickname) {
        hostName = nickname;
        hostController.onHostClicked(nickname);
    }

    @Override
    public void joinGame(String nickname, String code) {
        guestName = nickname;
        joinController.onJoinClicked(nickname, code);
    }

    private void onOpponentJoined(String opponentName) {
        guestName = opponentName;
        startGame();
    }

    @Override
    public void startGame() {
        // Only the host creates the Game; the host is player 0.
        if (hostName == null || guestName == null) {
            return;
        }
        startController.onStartMatchClicked(hostName, guestName);
        saveLoadController.setCurrentGame(presenter.getCurrentGame());
    }

    @Override
    public void endTurn() {
        endTurnController.onEndTurnClicked(presenter.getCurrentGame());
    }

    @Override
    public void endGame() {
        endGameController.onEndGameClicked(presenter.getCurrentGame());
    }

    @Override
    public void loadSave(String nickname) {
        // The MenuActions parameter is named nickname, but it carries the save slot name.
        saveLoadController.onLoadResultClicked(nickname);
    }

    @Override
    public void leaveLobby() {
        hostController.onCancelHostingClicked();
        hostName = null;
        guestName = null;
    }
}
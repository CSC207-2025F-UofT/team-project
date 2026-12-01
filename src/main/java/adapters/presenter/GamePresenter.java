package adapters.presenter;

import entity.Game;
import entity.GameResult;
import usecase.hostgame.HostGameOutputBoundary;
import usecase.joingame.JoinGameOutputBoundary;
import usecase.loadgame.LoadGameOutputBoundary;
import usecase.savegame.SaveGameOutputBoundary;
import usecase.startgame.StartGameOutputBoundary;

public class GamePresenter implements StartGameOutputBoundary,
        SaveGameOutputBoundary,
        LoadGameOutputBoundary, HostGameOutputBoundary, JoinGameOutputBoundary {

    private Game currentGame;
    private GameResult lastLoadedResult;
    private Runnable onGameChanged;

    public void setOnGameChanged(Runnable callback) { this.onGameChanged = callback; }
    public Game getCurrentGame() { return currentGame; }
    public GameResult getLastLoadedResult() { return lastLoadedResult; }

    @Override
    public void presentGameStarted(Game game) {
        this.currentGame = game;
        refresh();
    }

    @Override
    public void presentSaveSuccess(String slotName) {
        System.out.println("[Presenter] Result saved to slot: " + slotName);
    }

    @Override
    public void presentSaveFailure(String slotName, String reason) {
        System.err.println("[Presenter] Save failed (" + slotName + "): " + reason);
    }

    @Override
    public void presentResultLoaded(GameResult result) {
        this.lastLoadedResult = result;
        System.out.println("[Presenter] Loaded result: "
                + result.getPlayer1Name() + " " + result.getPlayer1Score()
                + " vs "
                + result.getPlayer2Name() + " " + result.getPlayer2Score()
                + " | winner = "
                + (result.isDraw() ? "DRAW" : result.getWinnerName())
                + " | endedAt = " + result.getEndedAt());
    }

    @Override
    public void presentLoadFailure(String slotName, String reason) {
        System.err.println("[Presenter] Load failed (" + slotName + "): " + reason);
    }

    @Override
    public void presentStartFailure(String reason) {
        System.err.println("[Presenter] Cannot start: " + reason);
    }

    private void refresh() { if (onGameChanged != null) onGameChanged.run(); }

    @Override
    public void presentRoomCreated(String roomCode, String hostName) {
        System.out.println("[Host] Room " + roomCode + " created by " + hostName);
    }

    @Override
    public void presentOpponentJoined(String opponentName) {
        System.out.println("[Host] Opponent joined: " + opponentName);
    }

    @Override
    public void presentHostFailure(String reason) {
        System.err.println("[Host] Failed: " + reason);
    }

    @Override
    public void presentHostCancelled() {
        System.out.println("[Host] Cancelled.");
    }

    @Override
    public void presentJoinedRoom(String roomCode, String hostName, String guestName) {
        System.out.println("[Join] " + guestName + " joined room " + roomCode);
    }

    @Override
    public void presentJoinFailure(String reason) {
        System.err.println("[Join] Failed: " + reason);
    }


}
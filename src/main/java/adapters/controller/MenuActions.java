package adapters.controller;

/** Includes the commands supported by the local game harness. */
public interface MenuActions extends LobbyActions {
    void endTurn();
    void endGame();
    void saveGame(String slotName);
}

package adapters.controller;

/** Controller entry points for menu actions that require work outside the view. */
public interface MenuActions {
    void showRules();
    void quit();

    void hostGame(String nickname);
    void joinGame(String nickname, String code);
    void endTurn();
    void endGame();
    void saveGame(String slotName);
    void loadSave(String nickname);

    /** Cancels a pending lobby request or leaves the current lobby. */
    void leaveLobby();

    void startGame();
}
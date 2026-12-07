package adapters.controller;

/** Navigation actions exposed by the title, play and lobby screens. */
public interface LobbyActions {
    void showRules();
    void quit();
    void hostGame(String nickname);
    void joinGame(String nickname, String code);
    void loadSave(String nickname);
    void leaveLobby();
    void startGame();
}

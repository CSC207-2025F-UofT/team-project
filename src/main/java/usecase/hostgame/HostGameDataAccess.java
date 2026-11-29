package usecase.hostgame;

public interface HostGameDataAccess {
    String createRoom(String hostName) throws Exception;
    void onOpponentJoined(OpponentJoinedListener listener);
    void close();

    @FunctionalInterface
    interface OpponentJoinedListener {
        void onJoined(String opponentName);
    }
}

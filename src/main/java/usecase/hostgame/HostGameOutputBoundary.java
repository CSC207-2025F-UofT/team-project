package usecase.hostgame;

public interface HostGameOutputBoundary {
    void presentRoomCreated(String roomCode, String hostName);
    void presentOpponentJoined(String opponentName);
    void presentHostFailure(String reason);
    void presentHostCancelled();
}
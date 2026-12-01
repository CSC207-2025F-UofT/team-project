package usecase.joingame;

public interface JoinGameOutputBoundary {
    void presentJoinedRoom(String roomCode, String hostName, String guestName);
    void presentJoinFailure(String reason);
}
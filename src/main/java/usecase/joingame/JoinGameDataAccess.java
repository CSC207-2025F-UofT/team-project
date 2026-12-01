package usecase.joingame;

public interface JoinGameDataAccess {
    void joinRoom(String guestName, String roomCode) throws Exception;

    void close();
}
package usecase.joingame;

public interface JoinGameDataAccess {
    /** Joins the room and returns the host's nickname. */
    String joinRoom(String nickname, String roomCode);
}
package yuhangusecase.castspell;

import entity.PendingCast;
import entity.Player;
import entity.board.Board;

import java.util.function.Supplier;

public interface CastGameDataAccess {
    // Serialize validation and mutation with every other action on this match.
    <T> T withGameLock(Supplier<T> operation);

    Board getBoard();

    // Return the active game's current player.
    Player getCurrentPlayer();

    PendingCast getPendingCast();

    // Save after the use case has checked that no cast is awaiting resolution.
    void savePendingCast(PendingCast pendingCast);
}

package usecase.playcard;

import entity.board.BoardPosition;

import java.util.Set;

public interface PlayCardInputBoundary {
    void playCard(PlayCardInputData inputData);

    /** Read-only, authoritative Character Card destinations; invalid selections return empty. */
    Set<BoardPosition> getValidDestinations(int handIndex);
}

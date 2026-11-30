package adapters.controller;

import entity.board.BoardPosition;
import usecase.playcard.PlayCardInputBoundary;
import usecase.playcard.PlayCardInputData;

import java.util.Objects;
import java.util.Set;

public class PlayCardController {
    private final PlayCardInputBoundary input;

    public PlayCardController(PlayCardInputBoundary input) {
        this.input = Objects.requireNonNull(input, "Play Card input boundary is required.");
    }

    public void onPlayCardClicked(int handIndex, int destinationX, int destinationY) {
        input.playCard(new PlayCardInputData(handIndex, destinationX, destinationY));
    }

    public Set<BoardPosition> getValidDestinations(int handIndex) {
        return input.getValidDestinations(handIndex);
    }
}

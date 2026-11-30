package usecase.playcard;

/** Immutable description of a completed play. The name is display data, never card identity. */
public record PlayCardOutputData(int handIndex, int destinationX, int destinationY, String cardName) {
}
